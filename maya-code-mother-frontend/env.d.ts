/// <reference types="vite/client" />

declare module 'json-bigint' {
  interface JsonBigOptions {
    storeAsString?: boolean
    strict?: boolean
    useNativeBigInt?: boolean
  }
  interface JsonBig {
    parse(text: string): unknown
    stringify(value: unknown): string
  }
  function JSONbig(options?: JsonBigOptions): JsonBig
  export default JSONbig
}
