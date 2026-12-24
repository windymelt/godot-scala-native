package godotscala

import sbt._
import scala.scalanative.sbtplugin.ScalaNativeCrossVersion

/** The parts of the plugin that differ between sbt 1 and sbt 2 and are not
  * covered by sbt2-compat. */
private[godotscala] object SbtCompat {

  /** The Scala Native version the files in `snpatch/` were copied from. Must
    * equal the sbt 1 `sbt-scala-native` version in language-binding-scala/build.sbt. */
  private val PatchedScalaNativeVersion = "0.5.10"

  /** Read by snpatch/Metadata (`Metadata.LastPackagesProperty`). */
  private val SnPatchLastPackagesProperty = "godot.scalanative.lastPackages"

  /** Adds the Scala Native platform suffix (e.g. `_native0.5_3`). */
  def nativeModule(organization: String, name: String, version: String): ModuleID =
    (organization % name % version).cross(ScalaNativeCrossVersion.binary)

  /** Warns when Scala Native is not the version the toolchain patch was made for. */
  def checkToolchain(log: Logger): Unit = {
    val current = scala.scalanative.nir.Versions.current
    if (current != PatchedScalaNativeVersion)
      log.warn(
        s"[godot] Scala Native $current on the build " +
          s"classpath, but the bundled toolchain patch targets $PatchedScalaNativeVersion. " +
          "Remove any sbt-scala-native override, or nativeLink may fail."
      )
  }

  /** Tells the patched toolchain Metadata (snpatch) which classes are the
    * project's own, so it numbers them last: adding a class or lambda then
    * shifts only the project's ids, not the whole program's. Ordering only —
    * never affects correctness. */
  def setProjectPackages(packages: Set[String]): Unit = {
    System.setProperty(SnPatchLastPackagesProperty, packages.toSeq.sorted.mkString(","))
    ()
  }
}
