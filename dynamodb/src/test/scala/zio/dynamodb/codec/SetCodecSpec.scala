package zio.dynamodb.codec

import zio.blocks.schema.*
import zio.dynamodb.{ AttributeValue, Codec }
import zio.test.Assertion.{ equalTo, isRight }
import zio.test.{ ZIOSpecDefault, _ }

import scala.collection.immutable.Map

object SetCodecSpec extends ZIOSpecDefault {

  final case class HasBigDecimalSet(set: Set[BigDecimal]) derives Schema
  // TODO: PoC - java.math.BigDecimal doesn't have a derived Schema in zio-blocks-schema
  // final case class HasJavaBigDecimalSet(set: Set[java.math.BigDecimal]) derives Schema
  final case class HasBigIntSet(set: Set[BigInt]) derives Schema
  // TODO: PoC - java.math.BigInteger doesn't have a derived Schema in zio-blocks-schema
  // final case class HasJavaBigIntegerSet(set: Set[java.math.BigInteger]) derives Schema
  final case class HasSetWithNonNativeType(set: Set[Boolean]) derives Schema

  override def spec: Spec[zio.test.TestEnvironment, Any] =
    suite("Set codecs")(
      suite("when encoding")(
        test("encodes set of BigDecimal natively") {

          val actual: AttributeValue =
            Codec.encoder(summon[Schema[HasBigDecimalSet]])(
              HasBigDecimalSet(Set(BigDecimal(1), BigDecimal(2)))
            )

          assert(actual.toString)(equalTo("Map(Map(String(set) -> NumberSet(Set(1, 2))))"))
        },
        // TODO: PoC - HasJavaBigDecimalSet commented out (no Schema for java.math.BigDecimal)
        test("encodes set of BigInt natively") {

          val actual: AttributeValue =
            Codec.encoder(summon[Schema[HasBigIntSet]])(
              HasBigIntSet(Set(BigInt(1), BigInt(2)))
            )

          assert(actual.toString)(equalTo("Map(Map(String(set) -> NumberSet(Set(1, 2))))"))
        },
        // TODO: PoC - HasJavaBigIntegerSet commented out (no Schema for java.math.BigInteger)
        test("encodes set with non native type as a list") {
          val actual: AttributeValue =
            Codec.encoder(summon[Schema[HasSetWithNonNativeType]])(HasSetWithNonNativeType(Set(true, false)))

          assert(actual.toString)(
            equalTo("Map(Map(String(set) -> List(Chunk(Bool(true),Bool(false)))))")
          )
        }
      ),
      suite("when decoding")(
        test("decodes set of BigDecimal natively") {
          val av = AttributeValue.Map(
            Map(AttributeValue.String("set") -> AttributeValue.NumberSet(Set(BigDecimal(1), BigDecimal(2))))
          )

          val actual = Codec.decoder(summon[Schema[HasBigDecimalSet]])(av)

          assert(actual)(isRight(equalTo(HasBigDecimalSet(Set(BigDecimal(1), BigDecimal(2))))))
        },
        // TODO: PoC - HasJavaBigDecimalSet commented out (no Schema for java.math.BigDecimal)
        test("decodes set of BigInt natively") {
          val av = AttributeValue.Map(
            Map(AttributeValue.String("set") -> AttributeValue.NumberSet(Set(BigDecimal(1), BigDecimal(2))))
          )

          val actual = Codec.decoder(summon[Schema[HasBigIntSet]])(av)

          assert(actual)(isRight(equalTo(HasBigIntSet(Set(BigInt(1), BigInt(2))))))
        },
        // TODO: PoC - HasJavaBigIntegerSet commented out (no Schema for java.math.BigInteger)
        test("decodes set with non native type") {
          val av = AttributeValue.Map(
            Map(
              AttributeValue.String("set") -> AttributeValue.List(
                List(AttributeValue.Bool(true), AttributeValue.Bool(false))
              )
            )
          )

          val actual = Codec.decoder(summon[Schema[HasSetWithNonNativeType]])(av)

          assert(actual)(isRight(equalTo(HasSetWithNonNativeType(Set(true, false)))))
        }
      )
    )

}
