# -*- coding: utf-8 -*-
"""Vision Transformer Demo for ExecuTorch

ExecuTorch demonstration showing how to export a Vision Transformer (ViT) model
and run inference using the ExecuTorch runtime with XNNPACK backend.
"""

import torch
from torchvision.models import vit_b_16, vit_l_16, vit_b_32
from torchvision.models.vision_transformer import ViT_B_16_Weights, ViT_L_16_Weights, ViT_B_32_Weights
from executorch import version
from executorch.runtime import Runtime
from executorch.exir import to_edge_transform_and_lower
from executorch.backends.xnnpack.partition.xnnpack_partitioner import XnnpackPartitioner
import ssl
import urllib.request


def main():
    """Main demonstration function for Vision Transformer."""
    print(f"PyTorch version: {torch.__version__}")
    print(f"ExecuTorch version: {version.__version__}")

    # Initialize ExecuTorch runtime
    runtime = Runtime.get()
    operator_names = runtime.operator_registry.operator_names
    print(f"Number of registered operators: {len(operator_names)}")

    # Load Vision Transformer model
    # Options: vit_b_16 (Base), vit_b_32 (Base/32), vit_l_16 (Large)
    print("Loading Vision Transformer (ViT-B/16) model...")

    # Using ViT-B/16 - good balance of performance and size
    vit_model = vit_b_16(weights=ViT_B_16_Weights.DEFAULT)
    model = vit_model.eval()  # Set to evaluation mode

    print(f"Model architecture: {model.__class__.__name__}")
    print(f"Number of parameters: {sum(p.numel() for p in model.parameters()):,}")

    # Define example inputs for model export
    # ViT typically uses 224x224 images, same as your MobileNet
    example_inputs = (torch.randn((1, 3, 224, 224)),)
    print(f"Input shape: {example_inputs[0].shape}")

    # Export the model to Core ATen graph
    print("Exporting ViT model to Core ATen graph...")
    try:
        exported_graph = torch.export.export(model, example_inputs)
        print("✅ Model export successful")
    except Exception as e:
        print(f"❌ Export failed: {e}")
        return

    # Transform and lower the graph
    print("Transforming and lowering with XNNPACK partitioner...")
    try:
        # Note: ViT may have some operations that aren't fully supported by XNNPACK
        # If this fails, try without partitioner: partitioner=[]
        executorch_program = to_edge_transform_and_lower(
            exported_graph,
            partitioner=[XnnpackPartitioner()]  # For accelerated CPU inference
        ).to_executorch()
        print("✅ Graph lowering successful with XNNPACK")
    except Exception as e:
        print(f"⚠️ XNNPACK partitioning failed: {e}")
        print("Trying without XNNPACK partitioner...")
        try:
            executorch_program = to_edge_transform_and_lower(
                exported_graph,
                partitioner=[]  # No acceleration, but should work
            ).to_executorch()
            print("✅ Graph lowering successful without XNNPACK")
        except Exception as e2:
            print(f"❌ Graph lowering failed: {e2}")
            return

    # Serialize to .pte file
    pte_path = "vit_b16.pte"
    print(f"Serializing ViT model to {pte_path}...")
    with open(pte_path, "wb") as file:
        executorch_program.write_to_file(file)

    # Get file size for reference
    import os
    file_size_mb = os.path.getsize(pte_path) / (1024 * 1024)
    print(f"Generated .pte file size: {file_size_mb:.2f} MB")

    # Load and run the serialized program
    print("Loading and testing the serialized ViT program...")
    program = runtime.load_program(pte_path)
    method = program.load_method("forward")

    # Test inference with same input size as MobileNet
    print("Running inference...")
    test_input = torch.randn((1, 3, 224, 224))
    output = method.execute([test_input])

    # Validate output (should be same as MobileNet: 1000 classes)
    assert len(output) == 1, f"Unexpected output length {len(output)}"
    assert output[0].size() == torch.Size([1, 1000]), f"Unexpected output size {output[0].size()}"

    print("✅ PASS - ViT model export and inference successful!")
    print(f"Output shape: {output[0].size()}")
    print(f"Output type: {output[0].dtype}")

    # Show some prediction statistics
    predictions = torch.softmax(output[0], dim=1)
    top5_probs, top5_indices = torch.topk(predictions, 5)
    print(f"Top 5 prediction probabilities: {top5_probs[0].tolist()}")
    print(f"Top 5 class indices: {top5_indices[0].tolist()}")


def compare_models():
    """Optional: Compare different ViT variants."""
    models = {
        "ViT-B/32": (vit_b_32, ViT_B_32_Weights.DEFAULT),
        "ViT-B/16": (vit_b_16, ViT_B_16_Weights.DEFAULT),
        # "ViT-L/16": (vit_l_16, ViT_L_16_Weights.DEFAULT),  # Very large
    }

    print("\nModel Comparison:")
    for name, (model_fn, weights) in models.items():
        model = model_fn(weights=weights)
        params = sum(p.numel() for p in model.parameters())
        print(f"{name}: {params:,} parameters")


if __name__ == "__main__":
    ssl._create_default_https_context = ssl._create_unverified_context

    # Compare model sizes (optional)
    compare_models()

    # Run main demo
    main()