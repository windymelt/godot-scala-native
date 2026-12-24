package godotscala

import sbt._

/** The parts of the plugin that differ between sbt 1 and sbt 2 and are not
  * covered by sbt2-compat. The toolchain patch (`snpatch/`) is sbt 1 only, so
  * its hooks do nothing here. */
private[godotscala] object SbtCompat {

  /** sbt 2's `%%` adds the Scala Native platform suffix itself. */
  def nativeModule(organization: String, name: String, version: String): ModuleID =
    organization %% name % version

  def checkToolchain(log: Logger): Unit = ()

  def setProjectPackages(packages: Set[String]): Unit = ()
}
