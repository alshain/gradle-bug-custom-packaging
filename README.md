## Actual problem
```shell
 .\gradlew.bat build 2>&1 --debug | rg custom-pack -C2
2025-12-10T14:39:40.152+0100 [DEBUG] [org.gradle.api.internal.artifacts.ivyservice.ivyresolve.CachingModuleComponentRepository] Detected non-existence of module 'my-group:my-artifact:1.2.99-SNAPSHOT' in resolver cache 'maven'
2025-12-10T14:39:40.153+0100 [DEBUG] [org.gradle.api.internal.artifacts.repositories.resolver.DefaultExternalResourceArtifactResolver] Loading file:/C:/workarea/open-source/gradle-problem/maven_repo/my-group/my-artifact/1.2.99-SNAPSHOT/my-artifact-1.2.99-SNAPSHOT.pom
vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv
vvvvvv This file does not exist!
2025-12-10T14:39:40.154+0100 [DEBUG] [org.gradle.api.internal.artifacts.repositories.resolver.DefaultExternalResourceArtifactResolver] Loading file:/C:/workarea/open-source/gradle-problem/maven_repo/my-group/my-artifact/1.2.99-SNAPSHOT/my-artifact-1.2.99-SNAPSHOT.custom-packaging
2025-12-10T14:39:40.154+0100 [DEBUG] [org.gradle.api.internal.artifacts.repositories.resolver.MavenResolver] POM file found for module 'my-group:my-artifact:1.2.99-SNAPSHOT' in repository 'MavenLocal' but no artifact found. Ignoring.
2025-12-10T14:39:40.154+0100 [DEBUG] [org.gradle.api.internal.artifacts.repositories.resolver.ExternalResourceResolver] No meta-data file or artifact found for module 'my-group:my-artifact:1.2.99-SNAPSHOT' in repository 'MavenLocal'
```

## Problem reported to user

Artifact does exist, but Gradle reports it as missing:

```
.\gradlew.bat build
SNIP
Execution failed for task ':compileJava'.
> Could not resolve all files for configuration ':compileClasspath'.
   > Could not resolve all dependencies for configuration ':compileClasspath'.
      > Could not find my-group:my-artifact:1.2.99-SNAPSHOT.
        Searched in the following locations:
          - https://OUR_NEXUS/repository/public/my-group/my-artifact/1.2.99-SNAPSHOT/maven-metadata.xml
          - https://OUR_NEXUS/repository/public/my-group/my-artifact/1.2.99-SNAPSHOT/my-artifact-1.2.99-SNAPSHOT.pom
          - file:/C:/workarea/open-source/gradle-problem/maven_repo/my-group/my-artifact/1.2.99-SNAPSHOT/maven-metadata.xml
          - file:/C:/workarea/open-source/gradle-problem/maven_repo/my-group/my-artifact/1.2.99-SNAPSHOT/my-artifact-1.2.99-SNAPSHOT.pom
        Required by:
            root project 'gradle-problem'
        Required by:
            root project 'gradle-problem'
```

If you were to publish the artifact to a remote maven repo and set `nexus` in `gradle.properties`, resolution will work fine.
I commented out the `nexus` variable because a non-existent remote repo will also fail the resolution.


## Offending Code

https://github.com/gradle/gradle/blob/f681f5cdbc2007392dbe3a705c236480002572e9/platforms/software/dependency-management/src/main/java/org/gradle/api/internal/artifacts/repositories/DefaultMavenLocalArtifactRepository.java#L117-L121

## Maven behavior
`mvn compile` runs fine
As you can see, Maven uses the *.jar file, irrespective of the custom packaging directive in the POM.


```
C:\workarea\open-source\gradle-problem> mvn compile "-Dmaven.repo.local=./maven_repo" -X | rg my-artifact
[DEBUG] Could not find metadata my-group:my-artifact:1.2.99-SNAPSHOT/maven-metadata.xml in local (C:\workarea\open-source\gradle-problem\.\maven_repo)
[DEBUG] my-group:my-artifact:1.2.99-SNAPSHOT/maven-metadata.xml was not found in https://NEXUS/repository/public during a previous attempt. This failure was cached in the local repository and resolution is not be reattempted until the update interval of nexus-repo has elapsed or updates are forced
[DEBUG] Could not find metadata my-group:my-artifact:1.2.99-SNAPSHOT/maven-metadata.xml in local (C:\workarea\open-source\gradle-problem\.\maven_repo)
[DEBUG] my-group:my-artifact:1.2.99-SNAPSHOT/maven-metadata.xml was not found in https://NEXUS/repository/public during a previous attempt. This failure was cached in the local repository and resolution is not be reattempted until the update interval of nexus-repo has elapsed or updates are forced
[DEBUG]    my-group:my-artifact:jar:1.2.99-SNAPSHOT:compile
[DEBUG]   (f) compilePath = [C:\workarea\open-source\gradle-problem\target\classes, C:\workarea\open-source\gradle-problem\.\maven_repo\my-group\my-artifact\1.2.99-SNAPSHOT\my-artifact-1.2.99-SNAPSHOT.jar
```


```
mvn --version
Apache Maven 3.9.5 (57804ffe001d7215b5e7bcb531cf83df38f93546)
Maven home: C:\workarea\Tools\apache-maven-3.9.5
Java version: 21.0.6, vendor: Eclipse Adoptium, runtime: C:\Workarea\Tools\temurin-openjdk-21.0.6
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```
