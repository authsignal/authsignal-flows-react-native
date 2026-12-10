package expo.modules.authsignalflows

import expo.modules.kotlin.exception.CodedException

internal class InvalidIdentifierException :
  CodedException(message = "An identifier is required. Provide one of `email`, `phoneNumber` or `username`.")
