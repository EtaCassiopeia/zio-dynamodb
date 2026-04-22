package zio.dynamodb.codec

// TODO: PoC - DynamicValueGen depends on zio-schema's DynamicValue, Schema ADT pattern matching
// (Schema.Primitive, Schema.Record, Schema.Enum1..22, Schema.Sequence, etc.)
// None of these exist in zio-blocks-schema.

object DynamicValueGen
