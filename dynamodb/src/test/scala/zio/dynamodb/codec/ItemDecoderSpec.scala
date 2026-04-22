package zio.dynamodb.codec

import zio.dynamodb._
import zio.dynamodb.DynamoDBError.ItemError
import zio.test.Assertion._
import zio.test.{ ZIOSpecDefault, _ }

import java.time.Instant

object ItemDecoderSpec extends ZIOSpecDefault with CodecTestFixtures {
  override def spec: Spec[Environment, Any] = suite("ItemDecoder Suite")(mainSuite)

  private val mainSuite = suite("Decoder Suite")(
    // TODO: PoC - recordSchema and enumSchema tests commented out (require zio-schema's Schema.record/enumeration)
    test("decoded currency") {
      val currency: java.util.Currency = java.util.Currency.getInstance("GBP")
      val expected                     = CaseClassOfCurrency(currency)

      val actual = DynamoDBQuery.fromItem[CaseClassOfCurrency](Item("c" -> "GBP"))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded list") {
      val expected = CaseClassOfList(List(1, 2))

      val actual = DynamoDBQuery.fromItem[CaseClassOfList](Item("nums" -> List(1, 2)))

      assert(actual)(isRight(equalTo(expected)))
    },
    // TODO: PoC - CaseClassOfChunk commented out in models.scala
    test("decoded empty list when field is missing") {
      val expected = CaseClassOfList(List.empty)

      val actual = DynamoDBQuery.fromItem[CaseClassOfList](Item.empty)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded option of Some") {
      val expected = CaseClassOfOption(Some(42))

      val actual = DynamoDBQuery.fromItem[CaseClassOfOption](Item("opt" -> 42))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes nested case class of an Optional field which is None") {
      val expected = CaseClassOfNestedCaseClassOfOption(id = 1, opt = CaseClassOfOption(None))

      val actual = DynamoDBQuery.fromItem[CaseClassOfNestedCaseClassOfOption](
        Item("id" -> 1, "opt" -> Map.empty[String, AttributeValue])
      )

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded option of None where value is null") {
      val expected = CaseClassOfOption(None)

      val actual = DynamoDBQuery.fromItem[CaseClassOfOption](Item("opt" -> null))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded option of None where field is missing") {
      val expected = CaseClassOfOption(None)

      val actual = DynamoDBQuery.fromItem[CaseClassOfOption](Item.empty)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded nested option of Some") {
      val expected = CaseClassOfNestedOption(Some(Some(42)))

      val actual = DynamoDBQuery.fromItem[CaseClassOfNestedOption](Item("opt" -> 42))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded nested option of None") {
      val expected = CaseClassOfNestedOption(None)

      val actual = DynamoDBQuery.fromItem[CaseClassOfNestedOption](Item("opt" -> null))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decoded simple case class") {
      val expected = SimpleCaseClass3(2, "Avi", flag = true)

      val actual = DynamoDBQuery.fromItem[SimpleCaseClass3](Item("id" -> 2, "name" -> "Avi", "flag" -> true))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes nested Items") {
      val expected = NestedCaseClass2(1, SimpleCaseClass3(2, "Avi", flag = true))

      val actual = DynamoDBQuery.fromItem[NestedCaseClass2](
        Item("id" -> 1, "nested" -> Item("id" -> 2, "name" -> "Avi", "flag" -> true))
      )

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes Instant") {
      val expected = CaseClassOfInstant(Instant.parse("2021-09-28T00:00:00Z"))

      val actual = DynamoDBQuery.fromItem[CaseClassOfInstant](Item("instant" -> "2021-09-28T00:00:00Z"))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes Ok ADT") {
      val expected = CaseClassOfStatus(Ok(List("1", "2")))

      val actual =
        DynamoDBQuery.fromItem[CaseClassOfStatus](Item("status" -> Item("Ok" -> Item("response" -> List("1", "2")))))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes Pending case object ADT") {
      val expected = CaseClassOfStatus(Pending)

      val actual =
        DynamoDBQuery.fromItem[CaseClassOfStatus](Item("status" -> Item("Pending" -> null)))

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decode tuple2") {
      val item     = new AttrMap(Map("tuple2" -> toAvTuple("1", 2)))
      val expected = CaseClassOfTuple2(("1", 2))

      val actual = DynamoDBQuery.fromItem[CaseClassOfTuple2](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decode tuple3") {
      val item     = new AttrMap(Map("tuple" -> toAvList(toAvTuple(1, 2), toAvNum(3))))
      val expected = CaseClassOfTuple3((1, 2, 3))

      val actual = DynamoDBQuery.fromItem[CaseClassOfTuple3](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes map") {
      val item     = Item("map" -> Map("One" -> 1, "Two" -> 2))
      val expected = CaseClassOfMapOfInt(Map("One" -> 1, "Two" -> 2))

      val actual = DynamoDBQuery.fromItem[CaseClassOfMapOfInt](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes map when field is missing") {
      val item     = Item.empty
      val expected = CaseClassOfMapOfInt(Map.empty)

      val actual = DynamoDBQuery.fromItem[CaseClassOfMapOfInt](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes set") {
      val item     = Item("set" -> Set(1, 2))
      val expected = CaseClassOfSetOfInt(Set(1, 2))

      val actual = DynamoDBQuery.fromItem[CaseClassOfSetOfInt](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes set when field is missing") {
      val item     = Item.empty
      val expected = CaseClassOfSetOfInt(Set.empty)

      val actual = DynamoDBQuery.fromItem[CaseClassOfSetOfInt](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes Either Right") {
      val item     = Item("either" -> Item("Right" -> 1))
      val expected = CaseClassOfEither(Right(1))

      val actual = DynamoDBQuery.fromItem[CaseClassOfEither](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    test("decodes Either Left") {
      val item     = Item("either" -> Item("Left" -> "boom"))
      val expected = CaseClassOfEither(Left("boom"))

      val actual = DynamoDBQuery.fromItem[CaseClassOfEither](item)

      assert(actual)(isRight(equalTo(expected)))
    },
    // TODO: PoC - Either with Fallback suite commented out (CaseClassOfEitherFallback, CaseClassOfNestedEitherFallback)
    test("decodes List of case class") {
      val item     = Item("elements" -> List(Item("id" -> 1, "name" -> "Avi", "flag" -> true)))
      val expected = CaseClassOfListOfCaseClass(List(SimpleCaseClass3(1, "Avi", flag = true)))

      val actual = DynamoDBQuery.fromItem[CaseClassOfListOfCaseClass](item)

      assert(actual)(isRight(equalTo(expected)))
    }
    // TODO: PoC - @discriminatorName, @caseName, @fieldName, @noDiscriminator tests commented out
    // (WithDiscriminatedEnum, Invoice, WithCaseObjectOnlyEnum, WithEnumWithoutDiscriminator, etc.)
  )

  // TODO: PoC - noDiscriminatorSuite commented out (depends on commented-out models)
}
