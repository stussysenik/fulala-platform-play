// @GENERATOR:play-routes-compiler
// @SOURCE:server/conf/routes

package controllers;

import router.RoutesPrefix;

public class routes {
  
  public static final controllers.ReverseAssets Assets = new controllers.ReverseAssets(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseMenuController MenuController = new controllers.ReverseMenuController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseGalleryController GalleryController = new controllers.ReverseGalleryController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseTvController TvController = new controllers.ReverseTvController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseHomeController HomeController = new controllers.ReverseHomeController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseQrController QrController = new controllers.ReverseQrController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseOrderController OrderController = new controllers.ReverseOrderController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseAuthController AuthController = new controllers.ReverseAuthController(RoutesPrefix.byNamePrefix());
  public static final controllers.ReverseHealthController HealthController = new controllers.ReverseHealthController(RoutesPrefix.byNamePrefix());

  public static class javascript {
    
    public static final controllers.javascript.ReverseAssets Assets = new controllers.javascript.ReverseAssets(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseMenuController MenuController = new controllers.javascript.ReverseMenuController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseGalleryController GalleryController = new controllers.javascript.ReverseGalleryController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseTvController TvController = new controllers.javascript.ReverseTvController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseHomeController HomeController = new controllers.javascript.ReverseHomeController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseQrController QrController = new controllers.javascript.ReverseQrController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseOrderController OrderController = new controllers.javascript.ReverseOrderController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseAuthController AuthController = new controllers.javascript.ReverseAuthController(RoutesPrefix.byNamePrefix());
    public static final controllers.javascript.ReverseHealthController HealthController = new controllers.javascript.ReverseHealthController(RoutesPrefix.byNamePrefix());
  }

}
