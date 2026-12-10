import ExpoModulesCore

final class InvalidIdentifierException: Exception {
  override var reason: String {
    "An identifier is required. Provide one of `email`, `phoneNumber` or `username`."
  }
}
