// ============================================================================
// Fulala platform — Scala.js (Laminar) + Play (SQLite) port of the Nuxt app.
// Three sbt projects:
//   shared  — cross-compiled JVM+JS: domain types, DTOs, i18n, JSON codecs
//   server  — Play Framework (JVM): SQLite schema, repos, API routes
//   client  — Scala.js + Laminar: all pages, components, client router
// ============================================================================

ThisBuild / organization := "cz.fulala"
ThisBuild / version      := "3.0.0"
ThisBuild / scalaVersion := "3.3.4"

// --- client bundle → server/public/main.js ----------------------------------
// Copies the freshly fastlinked client JS into public/ on every server compile
// so the served /assets/main.js is always the latest client build.
import sbt.IO
lazy val copyClientJs = taskKey[Unit]("Copy fastlinked client JS to server/public/")

lazy val shared = crossProject(JSPlatform, JVMPlatform)
  .crossType(sbtcrossproject.CrossType.Pure)
  .in(file("shared"))
  .settings(
    name := "shared",
    libraryDependencies ++= Seq(
      "com.lihaoyi" %%% "upickle" % Deps.upickle,
    ),
  )

lazy val sharedJVM = shared.jvm
lazy val sharedJS  = shared.js

lazy val server = (project in file("server"))
  .enablePlugins(PlayScala)
  .settings(
    name := "server",
    libraryDependencies ++= Seq(
      guice,
      "com.lihaoyi" %% "upickle"    % Deps.upickle,
      "org.xerial"   % "sqlite-jdbc" % Deps.sqliteJdbc,
      "org.mindrot"  % "jbcrypt"     % Deps.jbcrypt,
    ),
    // Single-package routes (no `routes` sub-package noise).
    Compile / routesGenerator := InjectedRoutesGenerator,
    // Copy the freshly fastlinked client bundle into public/ on each compile.
    Compile / compile := ((Compile / compile) dependsOn copyClientJs).value,
    copyClientJs := Def.task {
      val dir = (client / Compile / fastLinkJS / scalaJSLinkerOutputDirectory).value
      val source = dir / "main.js"
      val target = file("server/public/main.js")
      if (source.exists) {
        IO.copyFile(source, target)
        println(s"[copyClientJs] main.js → server/public/ (${target.length()} bytes)")
      } else {
        println(s"[copyClientJs] WARNING: not found: $source (run `client/fastLinkJS` first)")
      }
    }.value,
  )
  .dependsOn(sharedJVM)

lazy val client = (project in file("client"))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name := "client",
    libraryDependencies ++= Seq(
      "com.lihaoyi" %%% "upickle"  % Deps.upickle,
      "com.raquo"   %%% "laminar"  % Deps.laminar,
      "com.raquo"   %%% "waypoint" % Deps.waypoint,
    ),
    // Emit a single ES module the server can serve; no module-split complexity.
    scalaJSLinkerConfig ~= {
      _.withModuleKind(ModuleKind.ESModule)
       .withSourceMap(true)
    },
    scalaJSUseMainModuleInitializer := true,
  )
  .dependsOn(sharedJS)
