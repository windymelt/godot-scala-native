package godotscala

import java.nio.file.{Files, Path}

import sbt._
import sbt.Keys._
import xsbti.compile.AuxiliaryClassFiles

/** The parts of the plugin that differ between sbt 1 and sbt 2 and are not
  * covered by sbt2-compat. */
private[godotscala] object SbtCompat {

  /** sbt 2's `%%` adds the Scala Native platform suffix itself. */
  def nativeModule(organization: String, name: String, version: String): ModuleID =
    organization %% name % version

  /** sbt 2 restores cached compiler output as links to read-only files, and the
    * Scala Native compiler fails when it writes a `.nir` file through such a
    * link. Zinc removes outdated class files before it recompiles; this makes it
    * remove their `.nir` files too. */
  def settings: Seq[Setting[?]] =
    Seq(Compile, Test).map { config =>
      config / auxiliaryClassFiles := Def.uncached(
        (config / auxiliaryClassFiles).value :+ NirFiles
      )
    }

  private object NirFiles extends AuxiliaryClassFiles {

    /** The `.nir` files the compiler wrote for `classFile`: the class's own and
      * those of the lambdas in it (`Foo$$Lambda$1.nir`), which have no `.class`. */
    override def associatedFiles(classFile: Path): Array[Path] = {
      val name    = classFile.getFileName.toString.stripSuffix(".class")
      val own     = classFile.resolveSibling(s"$name.nir")
      val lambdas = IO.listFiles(
        classFile.getParent.toFile,
        (f: File) => f.getName.startsWith(s"$name$$$$Lambda$$") && f.getName.endsWith(".nir")
      )
      (own +: lambdas.toSeq.map(_.toPath)).filter(Files.exists(_)).toArray
    }
  }
}
