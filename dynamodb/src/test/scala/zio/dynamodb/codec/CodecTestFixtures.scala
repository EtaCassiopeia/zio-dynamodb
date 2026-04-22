package zio.dynamodb.codec

import zio.blocks.schema.*
import zio.dynamodb.{ AttributeValue, ToAttributeValue }

trait CodecTestFixtures {

  // TODO: PoC - recordSchema and enumSchema require zio-schema's Schema.record/Schema.enumeration/CaseSet/TypeId/FieldSet
  // which don't exist in zio-blocks-schema

  // lazy implicit val caseClassOfCurrencySchema: Schema[CaseClassOfCurrency] - derived via `derives Schema` on model
  // lazy implicit val nestedCaseClass2Schema: Schema[NestedCaseClass2] - derived via `derives Schema` on model
  // etc. - all schemas are derived on the model types themselves via `derives Schema`

  // TODO: PoC - CaseClassOfChunk commented out in models.scala
  // lazy implicit val caseClassOfChunk: Schema[CaseClassOfChunk] = ...

  def toAvString(s: String): AttributeValue.String                                         = AttributeValue.String(s)
  def toAvNum(i: Int): AttributeValue.Number                                               = AttributeValue.Number(BigDecimal(i))
  def toAvList(xs: AttributeValue*): AttributeValue.List                                   = AttributeValue.List(xs.toList)
  def toAvTuple[A: ToAttributeValue, B: ToAttributeValue](a: A, b: B): AttributeValue.List =
    toAvList(ToAttributeValue[A].toAttributeValue(a), ToAttributeValue[B].toAttributeValue(b))
}
