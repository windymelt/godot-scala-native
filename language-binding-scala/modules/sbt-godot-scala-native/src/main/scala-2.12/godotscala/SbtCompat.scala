package godotscala

import sbt._
import scala.scalanative.sbtplugin.ScalaNativeCrossVersion

/** The parts of the plugin that differ between sbt 1 and sbt 2 and are not
  * covered by sbt2-compat. */
private[godotscala] object SbtCompat {

  /** Adds the Scala Native platform suffix (e.g. `_native0.5_3`). */
  def nativeModule(organization: String, name: String, version: String): ModuleID =
    (organization % name % version).cross(ScalaNativeCrossVersion.binary)

  def settings: Seq[Setting[_]] = Seq.empty
}
