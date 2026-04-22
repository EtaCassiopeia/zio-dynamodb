package zio.dynamodb.codec

// TODO: PoC - SchemaGen is heavily tied to zio-schema's Schema ADT (Schema.Primitive, Schema.Record,
// Schema.Enum1..22, Schema.CaseClass1..24, CaseSet, FieldSet, TypeId, DynamicValue, Schema.Transform, etc.)
// None of these exist in zio-blocks-schema. This entire file needs to be redesigned.

object SchemaGen
