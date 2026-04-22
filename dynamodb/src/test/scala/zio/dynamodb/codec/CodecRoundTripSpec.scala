package zio.dynamodb.codec

import zio.blocks.schema.*
import zio.dynamodb.{ AttributeValue, Codec, DynamoDBQuery }
import zio.test.Assertion.{ equalTo, isRight }
import zio.test._
import zio.{ Chunk, ZIO }

import zio.test.{ Gen, Sized, ZIOSpecDefault }

object CodecRoundTripSpec extends ZIOSpecDefault with CodecTestFixtures {

  override def spec: Spec[Environment, Any] =
    suite("encode then decode suite")(
      simpleSuite,
      // TODO: PoC - eitherSuite, optionalSuite, recordSuite, sequenceSuite, enumerationSuite, transformSuite,
      // anySchemaSuite all depend on SchemaGen which requires zio-schema's Schema ADT
      caseClassSuite,
      bigSchemaSuite
    )

  // TODO: PoC - eitherSuite depends on SchemaGen
  // TODO: PoC - optionalSuite depends on SchemaGen
  // TODO: PoC - sequenceSuite depends on SchemaGen
  // TODO: PoC - recordSuite depends on SchemaGen and zio-schema's Schema.record/TypeId/FieldSet
  // TODO: PoC - enumerationSuite depends on SchemaGen and zio-schema's Schema.enumeration/CaseSet
  // TODO: PoC - transformSuite depends on SchemaGen
  // TODO: PoC - anySchemaSuite depends on SchemaGen and DynamicValueGen

  private val caseClassSuite = suite("case class")(
    test("basic") {
      check(searchRequestGen) { value =>
        assertEncodesThenDecodes(searchRequestSchema, value)
      }
    }
    // TODO: PoC - Singleton/case object test requires zio-schema's DeriveSchema.gen for case objects
  )

  private val simpleSuite = suite("simple suite")(
    test("unit") {
      assertEncodesThenDecodesPure(Schema[Unit], ())
    }
    // TODO: PoC - remaining tests depend on SchemaGen, SetSchemaGen
  )

  private val bigSchemaSuite = suite("big schema")(
    test("encodes CaseClass TwentyOne, decodes to Big") {
      // format: off
      val case21 = Case21(
        "id", "f0", "f1", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10",
        "f11", "f12", "f13", "f14", "f15", "f16", "f17", None, Some("f19")
      )

      val big = Big(
        "id", "f0", "f1", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10",
        "f11", "f12", "f13", "f14", "f15", "f16", "f17", None, Some("f19"),
        None, None, None, None, None, None, None, None, None, None, None
      )
      // format: on

      val item       = DynamoDBQuery.toItem(case21)
      val bigDecoded = DynamoDBQuery.fromItem[Big](item)

      assert(bigDecoded)(isRight(equalTo(big)))
    },
    test("encodes Big, decodes to CaseClass TwentyOne, preserving document level backwards compatibility") {
      // format: off
      val case21 = Case21(
        "id", "f0", "f1", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10",
        "f11", "f12", "f13", "f14", "f15", "f16", "f17", None, Some("f19")
      )

      val big = Big(
        "id", "f0", "f1", "f2", "f3", "f4", "f5", "f6", "f7", "f8", "f9", "f10",
        "f11", "f12", "f13", "f14", "f15", "f16", "f17", None, Some("f19"),
        None, None, None, None, None, None, None, None, None, None, None
      )
      // format: on

      val itemBig       = DynamoDBQuery.toItem(big)
      val itemCase21    = DynamoDBQuery.toItem(case21)
      val case21Decoded = DynamoDBQuery.fromItem[Case21](itemBig)

      assert(case21Decoded)(isRight(equalTo(case21))) &&
      assertTrue(
        itemBig.map.values.filter(_ == AttributeValue.Null) ==
          itemCase21.map.values.filter(_ == AttributeValue.Null)
      ) &&
      assertTrue(
        !itemBig.map.values.exists(_ == AttributeValue.Null) &&
          !itemCase21.map.values.exists(_ == AttributeValue.Null)
      )
    }
  )

  private def assertEncodesThenDecodesPure[A](schema: Schema[A], a: A) = {
    val enc = Codec.encoder(schema)
    val dec = Codec.decoder(schema)

    val encoded = enc(a)
    val decoded = dec(encoded)

    assert(decoded)(isRight(equalTo(a)))
  }

  private def assertEncodesThenDecodes[A](schema: Schema[A], a: A) =
    ZIO.succeed(assertEncodesThenDecodesPure(schema, a))

  case class SearchRequest(query: String, pageNumber: Int, resultPerPage: Int) derives Schema

  val searchRequestGen: Gen[Sized, SearchRequest] =
    for {
      query      <- Gen.string
      pageNumber <- Gen.int(Int.MinValue, Int.MaxValue)
      results    <- Gen.int(Int.MinValue, Int.MaxValue)
    } yield SearchRequest(query, pageNumber, results)

  val searchRequestSchema: Schema[SearchRequest] = Schema.derived[SearchRequest]

  sealed trait OneOf derives Schema
  final case class StringValue(value: String)   extends OneOf
  final case class IntValue(value: Int)         extends OneOf
  final case class BooleanValue(value: Boolean) extends OneOf

  final case class Enumeration(oneOf: OneOf) derives Schema

  sealed trait OneOf2 derives Schema
  case class StringValue2(value: String)                       extends OneOf2
  case class IntValue2(value: Int)                             extends OneOf2
  case class BooleanValue2(value: Boolean)                     extends OneOf2
  case class StringValue2Multi(value1: String, value2: String) extends OneOf2

  case class Enumeration2(oneOf: OneOf2) derives Schema

  // TODO: PoC - case object Singleton needs special handling for zio-blocks-schema derivation
  // case object Singleton
  // implicit val schemaObject: Schema[Singleton.type] = ...

  // TODO: PoC - nestedRecordSchema depends on zio-schema's Schema.record/TypeId
  // val nestedRecordSchema: Schema[ListMap[String, _]] = ...

  final case class Value(first: Int, second: Boolean) derives Schema
}
