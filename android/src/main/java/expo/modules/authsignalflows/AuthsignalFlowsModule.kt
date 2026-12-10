package expo.modules.authsignalflows

import com.authsignal.flows.AuthsignalFlows
import com.authsignal.flows.AuthsignalFlowsError
import com.authsignal.flows.FlowIdentifier
import expo.modules.kotlin.exception.Exceptions
import expo.modules.kotlin.functions.Coroutine
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class AuthsignalFlowsModule : Module() {
  private var authsignal: AuthsignalFlows? = null

  override fun definition() = ModuleDefinition {
    Name("AuthsignalFlows")

    Function("initialize") { tenantId: String, apiUrl: String, clientId: String? ->
      val context = appContext.reactContext ?: throw Exceptions.ReactContextLost()

      authsignal = AuthsignalFlows(context = context, tenantId = tenantId, apiUrl = apiUrl, clientId = clientId)
    }

    Function("setChallengeToken") { challengeToken: String ->
      client().setChallengeToken(challengeToken)
    }

    AsyncFunction("signIn") Coroutine { email: String?, phoneNumber: String?, username: String? ->
      val identifier = identifier(email, phoneNumber, username)

      runSdkCall { client().signIn(identifier) }
    }

    AsyncFunction("signUp") Coroutine { email: String?, phoneNumber: String?, username: String? ->
      val identifier = identifier(email, phoneNumber, username)

      runSdkCall { client().signUp(identifier) }
    }

    AsyncFunction("emailChallenge") Coroutine { email: String? ->
      runSdkCall { client().email.challenge(email) }
    }

    AsyncFunction("emailVerify") Coroutine { verificationCode: String ->
      runSdkCall { client().email.verify(verificationCode) }
    }

    AsyncFunction("smsChallenge") Coroutine { phoneNumber: String? ->
      runSdkCall { client().sms.challenge(phoneNumber) }
    }

    AsyncFunction("smsVerify") Coroutine { verificationCode: String ->
      runSdkCall { client().sms.verify(verificationCode) }
    }

    AsyncFunction("whatsappChallenge") Coroutine { phoneNumber: String? ->
      runSdkCall { client().whatsapp.challenge(phoneNumber) }
    }

    AsyncFunction("whatsappVerify") Coroutine { verificationCode: String ->
      runSdkCall { client().whatsapp.verify(verificationCode) }
    }

    AsyncFunction("passkeyRegister") Coroutine { username: String?, displayName: String? ->
      val activity = appContext.throwingActivity

      runSdkCall {
        client().passkey.register(
          activity = activity,
          username = username,
          displayName = displayName
        )
      }
    }

    AsyncFunction("passkeyVerify") Coroutine {
      autofill: Boolean,
      preferImmediatelyAvailableCredentials: Boolean,
      syncCredentials: Boolean ->
      val activity = appContext.throwingActivity

      runSdkCall {
        client().passkey.verify(
          activity = activity,
          autofill = autofill,
          preferImmediatelyAvailableCredentials = preferImmediatelyAvailableCredentials,
          syncCredentials = syncCredentials
        )
      }
    }

    Function("passkeyCancel") {
      authsignal?.passkey?.cancel()
    }

    AsyncFunction("passkeyShouldPromptToCreatePasskey") Coroutine { username: String? ->
      runSdkValue { client().passkey.shouldPromptToCreatePasskey(username) }
    }

    Function("passkeyIsSupported") {
      client().passkey.isSupported()
    }

    AsyncFunction("inappGetCredential") Coroutine { username: String? ->
      runSdkValue { client().inapp.getCredential(username) }?.let { ResponseSerializer.serialize(it) }
    }

    AsyncFunction("inappAddCredential") Coroutine {
      requireUserAuthentication: Boolean,
      _: String?,
      username: String? ->
      runSdkCall {
        client().inapp.addCredential(userAuthenticationRequired = requireUserAuthentication, username = username)
      }
    }

    AsyncFunction("inappRemoveCredential") Coroutine { username: String? ->
      runSdkValue { client().inapp.removeCredential(username) }
    }

    AsyncFunction("inappVerify") Coroutine { username: String? ->
      runSdkCall { client().inapp.verify(username) }
    }

    AsyncFunction("inappCreatePin") Coroutine { pin: String, username: String ->
      runSdkCall { client().inapp.createPin(pin, username) }
    }

    AsyncFunction("inappVerifyPin") Coroutine { pin: String, username: String ->
      runSdkCall { client().inapp.verifyPin(pin, username) }
    }

    AsyncFunction("inappDeletePin") Coroutine { username: String ->
      runSdkValue { client().inapp.deletePin(username) }
    }

    Function("inappGetAllPinUsernames") {
      client().inapp.getAllPinUsernames()
    }

    AsyncFunction("pushChallenge") Coroutine { ->
      runSdkCall { client().push.challenge() }
    }

    AsyncFunction("pushVerify") Coroutine { ->
      runSdkCall { client().push.verify() }
    }

    AsyncFunction("pushGetCredential") Coroutine { ->
      runSdkValue { client().push.getCredential() }?.let { ResponseSerializer.serialize(it) }
    }

    AsyncFunction("pushAddCredential") Coroutine {
      pushToken: String?,
      requireUserAuthentication: Boolean,
      _: String? ->
      runSdkCall {
        client().push.addCredential(pushToken = pushToken, userAuthenticationRequired = requireUserAuthentication)
      }
    }

    AsyncFunction("pushRemoveCredential") Coroutine { ->
      runSdkValue { client().push.removeCredential() }
    }

    AsyncFunction("pushUpdateCredential") Coroutine { pushToken: String?, resetExpiry: Boolean ->
      runSdkValue { client().push.updateCredential(pushToken, resetExpiry) }
    }

    AsyncFunction("pushGetChallenge") Coroutine { ->
      runSdkValue { client().push.getChallenge() }?.let { ResponseSerializer.serialize(it) }
    }

    AsyncFunction("pushUpdateChallenge") Coroutine {
      challengeId: String,
      approved: Boolean,
      verificationCode: String? ->
      runSdkValue { client().push.updateChallenge(challengeId, approved, verificationCode) }
    }

    AsyncFunction("sessionGetAccessToken") Coroutine { ->
      runSdkValue { client().session.getAccessToken() }
    }

    AsyncFunction("sessionRevoke") Coroutine { ->
      client().session.revoke()
    }
  }

  private suspend inline fun <reified T> runSdkCall(crossinline operation: suspend () -> T): Map<String, Any?> {
    return try {
      ResponseSerializer.serialize(operation())
    } catch (error: AuthsignalFlowsError) {
      throw AuthsignalFlowsException(error)
    }
  }

  private suspend inline fun <T> runSdkValue(crossinline operation: suspend () -> T): T {
    return try {
      operation()
    } catch (error: AuthsignalFlowsError) {
      throw AuthsignalFlowsException(error)
    }
  }

  private fun identifier(email: String?, phoneNumber: String?, username: String?): FlowIdentifier = when {
    email != null -> FlowIdentifier.Email(email)
    phoneNumber != null -> FlowIdentifier.PhoneNumber(phoneNumber)
    username != null -> FlowIdentifier.Username(username)
    else -> throw InvalidIdentifierException()
  }

  private fun client(): AuthsignalFlows = authsignal ?: throw NotInitializedException()
}
