package zio.dynamodb

import zio.test.{ ZIOSpecDefault }
import zio.test.Spec

// TODO: PoC - OpticsShouldRespectAnnotationsSpec depends on ProjectionExpression.accessors,
// @caseName, @discriminatorName, @fieldName annotations, Schema.CaseClass* and Schema.Enum*
// type annotations. All of these need to be redesigned for zio-blocks-schema.

object OpticsShouldRespectAnnotationsSpec extends ZIOSpecDefault {

  override def spec: Spec[Environment, Any] =
    suite("OpticsShouldRespectAnnotationsSpec (disabled)")(
    )
}
