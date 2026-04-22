package zio.dynamodb

import zio.test.ZIOSpecDefault
import zio.test.Spec

// TODO: PoC - ComplexAliasMapRenderSpec depends on ProjectionExpression.accessors and DeriveSchema.gen
// with Schema.CaseClass* type annotations, which don't exist in zio-blocks-schema.

object ComplexAliasMapRenderSpec extends ZIOSpecDefault {

  override def spec: Spec[Environment, Any] =
    suite("ComplexAliasMapRenderSpec (disabled)")(
    )
}
