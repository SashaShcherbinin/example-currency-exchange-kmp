import org.gradle.api.provider.Provider
import org.gradle.plugin.use.PluginDependenciesSpec
import org.gradle.plugin.use.PluginDependency
import org.gradle.plugin.use.PluginDependencySpec
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

fun PluginDependenciesSpec.id(provider: Provider<PluginDependency>): PluginDependencySpec {
    return id(provider.get().pluginId)
}

fun KotlinMultiplatformExtension.iosTargets(): List<KotlinNativeTarget> =
    listOf(iosArm64(), iosSimulatorArm64())
