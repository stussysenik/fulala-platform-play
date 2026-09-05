// @GENERATOR:play-routes-compiler
// @SOURCE:server/conf/routes

import play.api.mvc.Call


import _root_.controllers.Assets.Asset

// @LINE:6
package controllers {

  // @LINE:32
  class ReverseAssets(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:32
    def versioned(path:String, file:Asset): Call = {
    
      (path: @unchecked, file: @unchecked) match {
      
        // @LINE:32
        case (path, file) if path == "/public" =>
          implicit lazy val _rrc = new play.core.routing.ReverseRouteContext(Map(("path", "/public"))); _rrc
          Call("GET", _prefix + { _defaultPrefix } + "assets/" + implicitly[play.api.mvc.PathBindable[Asset]].unbind("file", file))
      
        // @LINE:37
        case (path, file) if path == "/public/food" =>
          implicit lazy val _rrc = new play.core.routing.ReverseRouteContext(Map(("path", "/public/food"))); _rrc
          Call("GET", _prefix + { _defaultPrefix } + "food/" + implicitly[play.api.mvc.PathBindable[Asset]].unbind("file", file))
      
      }
    
    }
  
  }

  // @LINE:14
  class ReverseMenuController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:14
    def index(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/menu")
    }
  
    // @LINE:15
    def flat(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/menu/flat")
    }
  
  }

  // @LINE:21
  class ReverseGalleryController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:21
    def index(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/gallery")
    }
  
  }

  // @LINE:23
  class ReverseTvController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:23
    def screen(slug:String): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/tv/" + play.core.routing.dynamicString(implicitly[play.api.mvc.PathBindable[String]].unbind("slug", slug)))
    }
  
  }

  // @LINE:31
  class ReverseHomeController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:31
    def index(): Call = {
      
      Call("GET", _prefix)
    }
  
  }

  // @LINE:17
  class ReverseQrController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:17
    def scan(): Call = {
      
      Call("POST", _prefix + { _defaultPrefix } + "api/qr/scan")
    }
  
    // @LINE:18
    def table(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/qr/table")
    }
  
    // @LINE:19
    def tables(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/qr/tables")
    }
  
  }

  // @LINE:25
  class ReverseOrderController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:25
    def create(): Call = {
      
      Call("POST", _prefix + { _defaultPrefix } + "api/order")
    }
  
    // @LINE:26
    def tracker(id:String): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/orders/" + play.core.routing.dynamicString(implicitly[play.api.mvc.PathBindable[String]].unbind("id", id)))
    }
  
    // @LINE:27
    def advance(id:String): Call = {
      
      Call("PATCH", _prefix + { _defaultPrefix } + "api/order/" + play.core.routing.dynamicString(implicitly[play.api.mvc.PathBindable[String]].unbind("id", id)))
    }
  
    // @LINE:28
    def list(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/orders")
    }
  
  }

  // @LINE:10
  class ReverseAuthController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:10
    def login(): Call = {
      
      Call("POST", _prefix + { _defaultPrefix } + "api/auth/login")
    }
  
    // @LINE:11
    def logout(): Call = {
      
      Call("POST", _prefix + { _defaultPrefix } + "api/auth/logout")
    }
  
    // @LINE:12
    def me(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "api/auth/me")
    }
  
  }

  // @LINE:6
  class ReverseHealthController(_prefix: => String) {
    def _defaultPrefix: String = {
      if (_prefix.endsWith("/")) "" else "/"
    }

  
    // @LINE:6
    def index(): Call = {
      
      Call("GET", _prefix + { _defaultPrefix } + "health")
    }
  
  }


}
