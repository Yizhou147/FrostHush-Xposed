// 独立 Xposed 模块（尝试版，不合并进霜息主线）：
// 本地构建（无 GITHUB_ACTIONS）优先使用国内镜像加速；xposed API 仓库 api.xposed.info。
pluginManagement {
    repositories {
        if (System.getenv("GITHUB_ACTIONS") == null) {
            maven("https://maven.aliyun.com/repository/gradle-plugin")
            maven("https://maven.aliyun.com/repository/google")
            maven("https://maven.aliyun.com/repository/central")
        }
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (System.getenv("GITHUB_ACTIONS") == null) {
            maven("https://maven.aliyun.com/repository/google")
            maven("https://maven.aliyun.com/repository/central")
        }
        google()
        mavenCentral()
        // libxposed 现代 API 发布在 jitpack
        maven("https://jitpack.io")
    }
}
rootProject.name = "focus-unlock-module"
include(":app")
