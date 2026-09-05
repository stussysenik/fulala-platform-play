// ============================================================================
// Server-only domain logic — faithful port of the Nuxt server/utils/domain.ts
// and server/utils/orderStateMachine.ts. Pure functions for pricing, order
// lifecycle, and the transition table that every route + UI component reads.
// ============================================================================
package fulala.server

import fulala.shared.{Order, OrderLine}

object Domain:
  val TaxRate = 0.15

  val BoardStatuses = List("confirmed", "preparing", "ready")

  def lineTotal(line: OrderLine): Int = line.unitPrice * line.quantity

  def computeTotals(lines: List[OrderLine]): (Int, Int, Int) =
    val subtotal = lines.map(lineTotal).sum
    val tax = (subtotal * TaxRate).round.toInt
    (subtotal, tax, subtotal + tax)

  // --- order state machine --------------------------------------------------

  enum Status:
    case Pending, Confirmed, Preparing, Ready, Served, Collected, Cancelled
    def name: String = toString.toLowerCase
    def isTerminal: Boolean = this == Served || this == Collected || this == Cancelled
    def isActive: Boolean = !isTerminal

  enum Channel:
    case Qr, Preorder, Walkin
    def name: String = toString.toLowerCase

  enum Actor:
    case Customer, Staff, Kitchen, Manager, System

  enum Effect:
    case PrintKitchenTicket, NotifyKitchen, NotifyCustomer, ReleaseTable, RefundPayment, CloseOrder, None

  case class Transition(from: Status, to: Status, actors: Set[Actor], channels: Set[Channel], effect: Effect)

  private val transitions: List[Transition] = List(
    Transition(Status.Pending, Status.Confirmed, Set(Actor.Staff, Actor.Manager, Actor.System), Set(Channel.Qr), Effect.NotifyKitchen),
    Transition(Status.Pending, Status.Cancelled, Set(Actor.Customer, Actor.Staff, Actor.Manager), Set(Channel.Qr), Effect.RefundPayment),
    Transition(Status.Confirmed, Status.Preparing, Set(Actor.Kitchen, Actor.Staff, Actor.Manager), Set(Channel.Qr, Channel.Preorder, Channel.Walkin), Effect.PrintKitchenTicket),
    Transition(Status.Confirmed, Status.Cancelled, Set(Actor.Staff, Actor.Manager), Set(Channel.Qr, Channel.Preorder, Channel.Walkin), Effect.RefundPayment),
    Transition(Status.Preparing, Status.Ready, Set(Actor.Kitchen, Actor.Staff, Actor.Manager), Set(Channel.Qr, Channel.Preorder, Channel.Walkin), Effect.NotifyCustomer),
    Transition(Status.Preparing, Status.Cancelled, Set(Actor.Kitchen, Actor.Manager), Set(Channel.Qr, Channel.Preorder, Channel.Walkin), Effect.RefundPayment),
    Transition(Status.Ready, Status.Served, Set(Actor.Staff, Actor.Manager), Set(Channel.Qr, Channel.Walkin), Effect.ReleaseTable),
    Transition(Status.Ready, Status.Collected, Set(Actor.Staff, Actor.Manager, Actor.Customer), Set(Channel.Preorder, Channel.Walkin), Effect.CloseOrder),
  )

  def canTransition(from: Status, to: Status, channel: Channel, actor: Actor): Boolean =
    transitions.exists(t => t.from == from && t.to == to && t.channels(channel) && t.actors(actor))

  def getTransition(from: Status, to: Status): Option[Transition] =
    transitions.find(t => t.from == from && t.to == to)

  def initialStatus(channel: Channel): Status = channel match
    case Channel.Qr => Status.Pending
    case Channel.Preorder | Channel.Walkin => Status.Confirmed

  // --- parsing helpers ------------------------------------------------------

  def parseStatus(s: String): Status = s.toLowerCase match
    case "pending" => Status.Pending
    case "confirmed" => Status.Confirmed
    case "preparing" => Status.Preparing
    case "ready" => Status.Ready
    case "served" => Status.Served
    case "collected" => Status.Collected
    case "cancelled" => Status.Cancelled
    case _ => Status.Pending

  def parseChannel(s: String): Channel = s.toLowerCase match
    case "qr" => Channel.Qr
    case "preorder" => Channel.Preorder
    case "walkin" | "walk-in" | "walk_in" => Channel.Walkin
    case _ => Channel.Qr

  def parseActor(s: String): Actor = s.toLowerCase match
    case "customer" => Actor.Customer
    case "kitchen" => Actor.Kitchen
    case "manager" => Actor.Manager
    case "system" => Actor.System
    case _ => Actor.Staff
