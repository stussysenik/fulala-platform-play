// @GENERATOR:play-routes-compiler
// @SOURCE:server/conf/routes

package router

import play.core.routing._
import play.core.routing.HandlerInvokerFactory._

import play.api.mvc._

import _root_.controllers.Assets.Asset

class Routes(
  override val errorHandler: play.api.http.HttpErrorHandler, 
  // @LINE:6
  HealthController_6: controllers.HealthController,
  // @LINE:10
  AuthController_2: controllers.AuthController,
  // @LINE:14
  MenuController_1: controllers.MenuController,
  // @LINE:17
  QrController_4: controllers.QrController,
  // @LINE:21
  GalleryController_3: controllers.GalleryController,
  // @LINE:23
  TvController_8: controllers.TvController,
  // @LINE:25
  OrderController_0: controllers.OrderController,
  // @LINE:31
  HomeController_7: controllers.HomeController,
  // @LINE:32
  Assets_5: controllers.Assets,
  val prefix: String
) extends GeneratedRouter {

  @javax.inject.Inject()
  def this(errorHandler: play.api.http.HttpErrorHandler,
    // @LINE:6
    HealthController_6: controllers.HealthController,
    // @LINE:10
    AuthController_2: controllers.AuthController,
    // @LINE:14
    MenuController_1: controllers.MenuController,
    // @LINE:17
    QrController_4: controllers.QrController,
    // @LINE:21
    GalleryController_3: controllers.GalleryController,
    // @LINE:23
    TvController_8: controllers.TvController,
    // @LINE:25
    OrderController_0: controllers.OrderController,
    // @LINE:31
    HomeController_7: controllers.HomeController,
    // @LINE:32
    Assets_5: controllers.Assets
  ) = this(errorHandler, HealthController_6, AuthController_2, MenuController_1, QrController_4, GalleryController_3, TvController_8, OrderController_0, HomeController_7, Assets_5, "/")

  def withPrefix(addPrefix: String): Routes = {
    val prefix = play.api.routing.Router.concatPrefix(addPrefix, this.prefix)
    router.RoutesPrefix.setPrefix(prefix)
    new Routes(errorHandler, HealthController_6, AuthController_2, MenuController_1, QrController_4, GalleryController_3, TvController_8, OrderController_0, HomeController_7, Assets_5, prefix)
  }

  private val defaultPrefix: String = {
    if (this.prefix.endsWith("/")) "" else "/"
  }

  def documentation = List(
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """health""", """controllers.HealthController.index()"""),
    ("""POST""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/auth/login""", """controllers.AuthController.login()"""),
    ("""POST""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/auth/logout""", """controllers.AuthController.logout()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/auth/me""", """controllers.AuthController.me()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/menu""", """controllers.MenuController.index()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/menu/flat""", """controllers.MenuController.flat()"""),
    ("""POST""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/qr/scan""", """controllers.QrController.scan()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/qr/table""", """controllers.QrController.table()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/qr/tables""", """controllers.QrController.tables()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/gallery""", """controllers.GalleryController.index()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/tv/""" + "$" + """slug<[^/]+>""", """controllers.TvController.screen(slug:String)"""),
    ("""POST""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/order""", """controllers.OrderController.create()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/orders/""" + "$" + """id<[^/]+>""", """controllers.OrderController.tracker(id:String)"""),
    ("""PATCH""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/order/""" + "$" + """id<[^/]+>""", """controllers.OrderController.advance(id:String)"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """api/orders""", """controllers.OrderController.list()"""),
    ("""GET""", this.prefix, """controllers.HomeController.index()"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """assets/""" + "$" + """file<.+>""", """controllers.Assets.versioned(path:String = "/public", file:Asset)"""),
    ("""GET""", this.prefix + (if(this.prefix.endsWith("/")) "" else "/") + """food/""" + "$" + """file<.+>""", """controllers.Assets.versioned(path:String = "/public/food", file:Asset)"""),
    Nil
  ).foldLeft(Seq.empty[(String, String, String)]) { (s,e) => e.asInstanceOf[Any] match {
    case r @ (_,_,_) => s :+ r.asInstanceOf[(String, String, String)]
    case l => s ++ l.asInstanceOf[List[(String, String, String)]]
  }}


  // @LINE:6
  private lazy val controllers_HealthController_index0_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("health")))
  )
  private lazy val controllers_HealthController_index0_invoker = createInvoker(
    HealthController_6.index(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.HealthController",
      "index",
      Nil,
      "GET",
      this.prefix + """health""",
      """ Health / boot check""",
      Seq()
    )
  )

  // @LINE:10
  private lazy val controllers_AuthController_login1_route = Route("POST",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/auth/login")))
  )
  private lazy val controllers_AuthController_login1_invoker = createInvoker(
    AuthController_2.login(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.AuthController",
      "login",
      Nil,
      "POST",
      this.prefix + """api/auth/login""",
      """ --- API (JSON) -------------------------------------------------------------
 auth""",
      Seq()
    )
  )

  // @LINE:11
  private lazy val controllers_AuthController_logout2_route = Route("POST",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/auth/logout")))
  )
  private lazy val controllers_AuthController_logout2_invoker = createInvoker(
    AuthController_2.logout(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.AuthController",
      "logout",
      Nil,
      "POST",
      this.prefix + """api/auth/logout""",
      """""",
      Seq()
    )
  )

  // @LINE:12
  private lazy val controllers_AuthController_me3_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/auth/me")))
  )
  private lazy val controllers_AuthController_me3_invoker = createInvoker(
    AuthController_2.me(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.AuthController",
      "me",
      Nil,
      "GET",
      this.prefix + """api/auth/me""",
      """""",
      Seq()
    )
  )

  // @LINE:14
  private lazy val controllers_MenuController_index4_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/menu")))
  )
  private lazy val controllers_MenuController_index4_invoker = createInvoker(
    MenuController_1.index(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.MenuController",
      "index",
      Nil,
      "GET",
      this.prefix + """api/menu""",
      """ menu""",
      Seq()
    )
  )

  // @LINE:15
  private lazy val controllers_MenuController_flat5_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/menu/flat")))
  )
  private lazy val controllers_MenuController_flat5_invoker = createInvoker(
    MenuController_1.flat(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.MenuController",
      "flat",
      Nil,
      "GET",
      this.prefix + """api/menu/flat""",
      """""",
      Seq()
    )
  )

  // @LINE:17
  private lazy val controllers_QrController_scan6_route = Route("POST",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/qr/scan")))
  )
  private lazy val controllers_QrController_scan6_invoker = createInvoker(
    QrController_4.scan(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.QrController",
      "scan",
      Nil,
      "POST",
      this.prefix + """api/qr/scan""",
      """ qr""",
      Seq()
    )
  )

  // @LINE:18
  private lazy val controllers_QrController_table7_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/qr/table")))
  )
  private lazy val controllers_QrController_table7_invoker = createInvoker(
    QrController_4.table(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.QrController",
      "table",
      Nil,
      "GET",
      this.prefix + """api/qr/table""",
      """""",
      Seq()
    )
  )

  // @LINE:19
  private lazy val controllers_QrController_tables8_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/qr/tables")))
  )
  private lazy val controllers_QrController_tables8_invoker = createInvoker(
    QrController_4.tables(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.QrController",
      "tables",
      Nil,
      "GET",
      this.prefix + """api/qr/tables""",
      """""",
      Seq()
    )
  )

  // @LINE:21
  private lazy val controllers_GalleryController_index9_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/gallery")))
  )
  private lazy val controllers_GalleryController_index9_invoker = createInvoker(
    GalleryController_3.index(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.GalleryController",
      "index",
      Nil,
      "GET",
      this.prefix + """api/gallery""",
      """ gallery""",
      Seq()
    )
  )

  // @LINE:23
  private lazy val controllers_TvController_screen10_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/tv/"), DynamicPart("slug", """[^/]+""", encodeable=true)))
  )
  private lazy val controllers_TvController_screen10_invoker = createInvoker(
    TvController_8.screen(fakeValue[String]),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.TvController",
      "screen",
      Seq(classOf[String]),
      "GET",
      this.prefix + """api/tv/""" + "$" + """slug<[^/]+>""",
      """ tv signage""",
      Seq()
    )
  )

  // @LINE:25
  private lazy val controllers_OrderController_create11_route = Route("POST",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/order")))
  )
  private lazy val controllers_OrderController_create11_invoker = createInvoker(
    OrderController_0.create(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.OrderController",
      "create",
      Nil,
      "POST",
      this.prefix + """api/order""",
      """ orders""",
      Seq()
    )
  )

  // @LINE:26
  private lazy val controllers_OrderController_tracker12_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/orders/"), DynamicPart("id", """[^/]+""", encodeable=true)))
  )
  private lazy val controllers_OrderController_tracker12_invoker = createInvoker(
    OrderController_0.tracker(fakeValue[String]),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.OrderController",
      "tracker",
      Seq(classOf[String]),
      "GET",
      this.prefix + """api/orders/""" + "$" + """id<[^/]+>""",
      """""",
      Seq()
    )
  )

  // @LINE:27
  private lazy val controllers_OrderController_advance13_route = Route("PATCH",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/order/"), DynamicPart("id", """[^/]+""", encodeable=true)))
  )
  private lazy val controllers_OrderController_advance13_invoker = createInvoker(
    OrderController_0.advance(fakeValue[String]),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.OrderController",
      "advance",
      Seq(classOf[String]),
      "PATCH",
      this.prefix + """api/order/""" + "$" + """id<[^/]+>""",
      """""",
      Seq()
    )
  )

  // @LINE:28
  private lazy val controllers_OrderController_list14_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("api/orders")))
  )
  private lazy val controllers_OrderController_list14_invoker = createInvoker(
    OrderController_0.list(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.OrderController",
      "list",
      Nil,
      "GET",
      this.prefix + """api/orders""",
      """""",
      Seq()
    )
  )

  // @LINE:31
  private lazy val controllers_HomeController_index15_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix)))
  )
  private lazy val controllers_HomeController_index15_invoker = createInvoker(
    HomeController_7.index(),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.HomeController",
      "index",
      Nil,
      "GET",
      this.prefix + """""",
      """ --- Static client bundle ---------------------------------------------------""",
      Seq()
    )
  )

  // @LINE:32
  private lazy val controllers_Assets_versioned16_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("assets/"), DynamicPart("file", """.+""", encodeable=false)))
  )
  private lazy val controllers_Assets_versioned16_invoker = createInvoker(
    Assets_5.versioned(fakeValue[String], fakeValue[Asset]),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.Assets",
      "versioned",
      Seq(classOf[String], classOf[Asset]),
      "GET",
      this.prefix + """assets/""" + "$" + """file<.+>""",
      """""",
      Seq()
    )
  )

  // @LINE:37
  private lazy val controllers_Assets_versioned17_route = Route("GET",
    PathPattern(List(StaticPart(this.prefix), StaticPart(this.defaultPrefix), StaticPart("food/"), DynamicPart("file", """.+""", encodeable=false)))
  )
  private lazy val controllers_Assets_versioned17_invoker = createInvoker(
    Assets_5.versioned(fakeValue[String], fakeValue[Asset]),
    play.api.routing.HandlerDef(this.getClass.getClassLoader,
      "router",
      "controllers.Assets",
      "versioned",
      Seq(classOf[String], classOf[Asset]),
      "GET",
      this.prefix + """food/""" + "$" + """file<.+>""",
      """ --- Food images ------------------------------------------------------------
 Nuxt serves public/food at /food (root-mounted); honor that contract so the
 /food/<file> URLs stored in menu_items.imageUrl resolve without rewriting seed data.""",
      Seq()
    )
  )


  def routes: PartialFunction[RequestHeader, Handler] = {
  
    // @LINE:6
    case controllers_HealthController_index0_route(params@_) =>
      call { 
        controllers_HealthController_index0_invoker.call(HealthController_6.index())
      }
  
    // @LINE:10
    case controllers_AuthController_login1_route(params@_) =>
      call { 
        controllers_AuthController_login1_invoker.call(AuthController_2.login())
      }
  
    // @LINE:11
    case controllers_AuthController_logout2_route(params@_) =>
      call { 
        controllers_AuthController_logout2_invoker.call(AuthController_2.logout())
      }
  
    // @LINE:12
    case controllers_AuthController_me3_route(params@_) =>
      call { 
        controllers_AuthController_me3_invoker.call(AuthController_2.me())
      }
  
    // @LINE:14
    case controllers_MenuController_index4_route(params@_) =>
      call { 
        controllers_MenuController_index4_invoker.call(MenuController_1.index())
      }
  
    // @LINE:15
    case controllers_MenuController_flat5_route(params@_) =>
      call { 
        controllers_MenuController_flat5_invoker.call(MenuController_1.flat())
      }
  
    // @LINE:17
    case controllers_QrController_scan6_route(params@_) =>
      call { 
        controllers_QrController_scan6_invoker.call(QrController_4.scan())
      }
  
    // @LINE:18
    case controllers_QrController_table7_route(params@_) =>
      call { 
        controllers_QrController_table7_invoker.call(QrController_4.table())
      }
  
    // @LINE:19
    case controllers_QrController_tables8_route(params@_) =>
      call { 
        controllers_QrController_tables8_invoker.call(QrController_4.tables())
      }
  
    // @LINE:21
    case controllers_GalleryController_index9_route(params@_) =>
      call { 
        controllers_GalleryController_index9_invoker.call(GalleryController_3.index())
      }
  
    // @LINE:23
    case controllers_TvController_screen10_route(params@_) =>
      call(params.fromPath[String]("slug", None)) { (slug) =>
        controllers_TvController_screen10_invoker.call(TvController_8.screen(slug))
      }
  
    // @LINE:25
    case controllers_OrderController_create11_route(params@_) =>
      call { 
        controllers_OrderController_create11_invoker.call(OrderController_0.create())
      }
  
    // @LINE:26
    case controllers_OrderController_tracker12_route(params@_) =>
      call(params.fromPath[String]("id", None)) { (id) =>
        controllers_OrderController_tracker12_invoker.call(OrderController_0.tracker(id))
      }
  
    // @LINE:27
    case controllers_OrderController_advance13_route(params@_) =>
      call(params.fromPath[String]("id", None)) { (id) =>
        controllers_OrderController_advance13_invoker.call(OrderController_0.advance(id))
      }
  
    // @LINE:28
    case controllers_OrderController_list14_route(params@_) =>
      call { 
        controllers_OrderController_list14_invoker.call(OrderController_0.list())
      }
  
    // @LINE:31
    case controllers_HomeController_index15_route(params@_) =>
      call { 
        controllers_HomeController_index15_invoker.call(HomeController_7.index())
      }
  
    // @LINE:32
    case controllers_Assets_versioned16_route(params@_) =>
      call(Param[String]("path", Right("/public")), params.fromPath[Asset]("file", None)) { (path, file) =>
        controllers_Assets_versioned16_invoker.call(Assets_5.versioned(path, file))
      }
  
    // @LINE:37
    case controllers_Assets_versioned17_route(params@_) =>
      call(Param[String]("path", Right("/public/food")), params.fromPath[Asset]("file", None)) { (path, file) =>
        controllers_Assets_versioned17_invoker.call(Assets_5.versioned(path, file))
      }
  }
}
