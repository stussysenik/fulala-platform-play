// ============================================================================
// Orders — place, track, and advance orders. Faithful port of the Nuxt
// server/api/order/*.ts and server/api/orders/*.ts. Server-authoritative
// pricing: client prices are discarded, every line is re-priced off the menu.
// ============================================================================
package controllers

import javax.inject._
import play.api.mvc._
import upickle.default._
import fulala.server.{AuthService, Repo, Domain}
import fulala.server.OrderCreated
import fulala.shared.{CreateOrderRequest, Order, OrderLine, OrderTracker}

@Singleton
class OrderController @Inject()(cc: ControllerComponents, auth: AuthService, repo: Repo) extends AbstractController(cc):

  // POST /api/order  →  place an order (server-repriced, session-aware)
  def create(): Action[AnyContent] = Action { implicit request =>
    try
      val input = read[CreateOrderRequest](request.body.asJson.map(_.toString).getOrElse("{}"))
      val now = System.currentTimeMillis()

      // 1. Re-price every line off the live menu (never trust the client).
      val lines: List[OrderLine] = input.lines.map { l =>
        val item = repo.getMenuItem(l.menuItemId)
        if item.isEmpty then throw new IllegalArgumentException(s"Unknown item: ${l.menuItemId}")
        val i = item.get
        if !i.isAvailable then throw new IllegalArgumentException(s"Item unavailable: ${i.name}")
        fulala.shared.OrderLine(
          id = repo.newId(), menuItemId = i.id, name = i.name,
          unitPrice = i.price, quantity = l.quantity, options = l.options, note = l.note,
        )
      }
      val (subtotal, tax, total) = Domain.computeTotals(lines)

      // 2. Resolve table session (optional — guest can order without a table).
      val tableSession = input.tableToken.flatMap(repo.getTableSessionByToken)
      val (dayKey, dailyNumber) = tableSession match
        case Some(_) => (Some(repo.dayKeyNow()), Some(repo.nextOrderNumber(repo.dayKeyNow(), "main")))
        case None => (None, None)

      // 3. Initial status from the state machine based on channel.
      val channel = Domain.parseChannel(input.tableToken.map(_ => "qr").getOrElse("walkin"))
      val initialStatus = Domain.initialStatus(channel)

      val order = Order(
        id = repo.newId(), orderType = "dine_in", fulfilment = Some("eat_in"),
        status = initialStatus.name, channel = channel.name,
        tableToken = input.tableToken, customerName = input.customerName,
        lines = lines, payments = Nil, subtotal = subtotal, tax = tax, total = total,
        note = input.note, createdBy = "waiter", createdAt = now, dueAt = now,
      )
      repo.insertOrder(order)

      Ok(write(OrderCreated(order.id, total, order.status)))
    catch
      case e: IllegalArgumentException => BadRequest(write(Map("error" -> e.getMessage)))
      case _: Exception => BadRequest(write(Map("error" -> "invalid request")))
  }

  // GET /api/orders/:id  →  public order status for the live tracker (no auth:
  // the order id is the bearer secret — it's a UUID).
  def tracker(id: String): Action[AnyContent] = Action { implicit request =>
    repo.getOrder(id) match
      case None => NotFound(write(Map("error" -> "order not found")))
      case Some(o) =>
        val tableLabel = o.tableToken.flatMap(t => repo.getTableSessionByToken(t).flatMap { s =>
          s.tableId.flatMap(repo.getDiningTableById).map(_.label)
        })
        val paid = o.payments.exists(_.status == "captured")
        val refunded = o.payments.exists(_.status == "refunded")
        Ok(write(OrderTracker(
          id = o.id, status = o.status, channel = o.channel, dailyNumber = None,
          dayKey = None, tableLabel = tableLabel, lines = o.lines,
          subtotal = o.subtotal, tax = o.tax, total = o.total, createdAt = o.createdAt,
          paid = paid, refunded = refunded,
        )))
  }

  // PATCH /api/order/:id  →  advance an order's status (kitchen/waiter action).
  def advance(id: String): Action[AnyContent] = Action { implicit request =>
    try
      val body = read[Map[String, String]](request.body.asJson.map(_.toString).getOrElse("{}"))
      val to = body.getOrElse("status", "")
      repo.getOrder(id) match
        case None => NotFound(write(Map("error" -> "order not found")))
        case Some(o) =>
          val from = Domain.parseStatus(o.status)
          val target = Domain.parseStatus(to)
          // All API callers are staff for now.
          if !Domain.canTransition(from, target, Domain.parseChannel(o.channel), Domain.Actor.Staff) then
            Conflict(write(Map("error" -> s"Illegal transition: ${from.name} → ${target.name}")))
          else
            repo.updateOrderStatus(id, target.name)
            Ok(write(Map("id" -> id, "status" -> target.name)))
    catch case _: Exception => BadRequest(write(Map("error" -> "invalid request")))
  }

  // GET /api/orders?status=confirmed  →  list orders by status (kitchen board)
  def list(): Action[AnyContent] = Action { implicit request =>
    val status = request.getQueryString("status").getOrElse("confirmed")
    val orders = repo.listAllOrders().filter(_.status == status)
    Ok(write(orders))
  }
