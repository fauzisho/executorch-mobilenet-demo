# 🍋 Publishing Lemon Library

## Overview

This guide explains how to publish the Lemon library to Maven Central or JitPack for public distribution.

## Option 1: Maven Central (Recommended for Production)

### Prerequisites

1. **Sonatype Account**
   - Register at https://issues.sonatype.org
   - Create a ticket to claim your group ID (e.g., `com.zi`)

2. **GPG Key**
   ```bash
   # Generate GPG key
   gpg --gen-key
   
   # List keys
   gpg --list-keys
   
   # Export public key
   gpg --keyserver keyserver.ubuntu.com --send-keys YOUR_KEY_ID
   ```

3. **gradle.properties**
   ```properties
   signing.keyId=YOUR_KEY_ID
   signing.password=YOUR_GPG_PASSWORD
   signing.secretKeyRingFile=/path/to/secring.gpg
   
   ossrhUsername=YOUR_SONATYPE_USERNAME
   ossrhPassword=YOUR_SONATYPE_PASSWORD
   ```

### Update build.gradle.kts

Add to `lemon/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21"
    id("maven-publish")
    id("signing")
}

// ... existing android config ...

publishing {
    publications {
        create<MavenPublication>("release") {
            groupId = "com.zi"
            artifactId = "lemon"
            version = "0.1.0"
            
            afterEvaluate {
                from(components["release"])
            }
            
            pom {
                name.set("Lemon")
                description.set("Performance evaluation framework for ExecuTorch models on Android")
                url.set("https://github.com/YOUR_USERNAME/lemon")
                
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                
                developers {
                    developer {
                        id.set("yourname")
                        name.set("Your Name")
                        email.set("your.email@example.com")
                    }
                }
                
                scm {
                    connection.set("scm:git:git://github.com/YOUR_USERNAME/lemon.git")
                    developerConnection.set("scm:git:ssh://github.com/YOUR_USERNAME/lemon.git")
                    url.set("https://github.com/YOUR_USERNAME/lemon")
                }
            }
        }
    }
    
    repositories {
        maven {
            name = "sonatype"
            url = uri("https://oss.sonatype.org/service/local/staging/deploy/maven2/")
            credentials {
                username = project.findProperty("ossrhUsername") as String?
                password = project.findProperty("ossrhPassword") as String?
            }
        }
    }
}

signing {
    sign(publishing.publications["release"])
}
```

### Publish

```bash
# Build AAR
./gradlew :lemon:assembleRelease

# Publish to staging
./gradlew :lemon:publishReleasePublicationToSonatypeRepository

# Release (through Sonatype UI or CLI)
# Wait ~2 hours for sync to Maven Central
```

### Usage After Publishing

```kotlin
dependencies {
    implementation("com.zi:lemon:0.1.0")
}
```

---

## Option 2: JitPack (Easiest, Instant)

### Prerequisites

1. **GitHub Repository**
   - Push code to GitHub
   - Create a release tag

### Steps

1. **Tag a release**
   ```bash
   git tag 0.1.0
   git push origin 0.1.0
   ```

2. **Visit JitPack**
   - Go to https://jitpack.io
   - Enter your repo: `https://github.com/YOUR_USERNAME/lemon`
   - Click "Get it" and "Build"

3. **Update build.gradle.kts (Root)**
   ```kotlin
   allprojects {
       repositories {
           maven { url = uri("https://jitpack.io") }
       }
   }
   ```

4. **Update build.gradle.kts (lemon module)**
   ```kotlin
   publishing {
       publications {
           create<MavenPublication>("release") {
               groupId = "com.github.YOUR_USERNAME"
               artifactId = "lemon"
               version = "0.1.0"
               
               afterEvaluate {
                   from(components["release"])
               }
           }
       }
   }
   ```

### Usage After Publishing

```kotlin
// Add JitPack repository
repositories {
    maven { url = uri("https://jitpack.io") }
}

// Add dependency
dependencies {
    implementation("com.github.YOUR_USERNAME:lemon:0.1.0")
}
```

---

## Option 3: GitHub Packages

### Setup

Add to `lemon/build.gradle.kts`:

```kotlin
publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/YOUR_USERNAME/lemon")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_ACTOR")
                password = project.findProperty("gpr.token") as String? ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
    
    publications {
        create<MavenPublication>("gpr") {
            from(components["release"])
            
            groupId = "com.zi"
            artifactId = "lemon"
            version = "0.1.0"
        }
    }
}
```

### Publish

```bash
./gradlew :lemon:publish
```

### Usage

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/YOUR_USERNAME/lemon")
        credentials {
            username = YOUR_GITHUB_USERNAME
            password = YOUR_GITHUB_TOKEN
        }
    }
}

dependencies {
    implementation("com.zi:lemon:0.1.0")
}
```

---

## Version Management

### Semantic Versioning

Follow SemVer: `MAJOR.MINOR.PATCH`

- **MAJOR**: Breaking changes
- **MINOR**: New features (backwards compatible)
- **PATCH**: Bug fixes

Example progression:
- `0.1.0` - Initial release
- `0.1.1` - Bug fix
- `0.2.0` - New metric added
- `1.0.0` - Production ready

### Version Tags

```bash
# Create version tags
git tag -a v0.1.0 -m "Initial release"
git push origin v0.1.0

# List tags
git tag

# Delete tag
git tag -d v0.1.0
git push origin --delete v0.1.0
```

---

## Release Checklist

Before each release:

- [ ] Update version in `build.gradle.kts`
- [ ] Update `README.md` with new features
- [ ] Update `CHANGELOG.md`
- [ ] Run all tests
- [ ] Build AAR successfully
- [ ] Test in sample app
- [ ] Create git tag
- [ ] Push to repository
- [ ] Publish to Maven/JitPack
- [ ] Update documentation

---

## Distribution Comparison

| Feature | Maven Central | JitPack | GitHub Packages |
|---------|--------------|---------|-----------------|
| **Setup Difficulty** | ⭐⭐⭐⭐ Hard | ⭐ Easy | ⭐⭐ Medium |
| **Build Time** | Manual | Automatic | Automatic |
| **Public Access** | ✅ Yes | ✅ Yes | ⚠️ Auth required |
| **CDN** | ✅ Yes | ✅ Yes | ❌ No |
| **Caching** | ✅ Good | ⭐⭐ OK | ⭐⭐ OK |
| **Recommended For** | Production | Quick testing | Private repos |

---

## Recommendation

**For Lemon Library:**

1. **Start with JitPack** (Quick testing, easy setup)
2. **Move to Maven Central** (When stable, for production use)

**Reasoning:**
- JitPack allows rapid iteration during development
- Maven Central provides better reliability and CDN for production
- GitHub Packages good for private/internal libraries

---

## CI/CD Integration

### GitHub Actions for Auto-Publishing

Create `.github/workflows/publish.yml`:

```yaml
name: Publish to JitPack

on:
  release:
    types: [created]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Build with Gradle
      run: ./gradlew :lemon:assembleRelease
    
    - name: Publish to JitPack
      run: ./gradlew :lemon:publish
      env:
        JITPACK_TOKEN: ${{ secrets.JITPACK_TOKEN }}
```

---

## Documentation

### Required Documentation

1. **README.md** - Overview and quick start
2. **LEMON_GUIDE.md** - Comprehensive guide
3. **API_REFERENCE.md** - Detailed API documentation
4. **CHANGELOG.md** - Version history
5. **LICENSE** - Apache 2.0

### KDoc Comments

All public APIs should have KDoc:

```kotlin
/**
 * Evaluates ExecuTorch model performance.
 * 
 * @param modelPath Path to .pte model file
 * @param inputs List of test inputs
 * @return Evaluation result with metrics
 * @throws IllegalStateException if model fails to load
 */
suspend fun evaluate(
    modelPath: String,
    inputs: List<Array<EValue>>
): EvaluationResult
```

---

## Support & Community

1. **GitHub Issues** - Bug reports and feature requests
2. **Discussions** - Q&A and community support
3. **Discord/Slack** - Real-time community chat
4. **Documentation Site** - Hosted docs (GitHub Pages)

---

## Next Steps

1. ✅ Build and test locally
2. 📝 Write comprehensive documentation
3. 🚀 Publish to JitPack for testing
4. 📊 Gather user feedback
5. 🔄 Iterate and improve
6. 🎉 Publish to Maven Central

---

Made with 🍋 for the ExecuTorch community
