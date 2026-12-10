import { Platform } from 'react-native';

import type { FlowIdentifier, SignInResponse } from './AuthsignalFlows.types';
import AuthsignalFlowsModule from './AuthsignalFlowsModule';
import { AuthsignalFlowEmail } from './email';
import { mapNativeError } from './errors';
import { AuthsignalFlowInApp } from './inapp';
import { AuthsignalFlowPasskey } from './passkey';
import { AuthsignalFlowPush } from './push';
import { AuthsignalFlowSession } from './session';
import { AuthsignalFlowSms } from './sms';
import { AuthsignalFlowWhatsapp } from './whatsapp';

export type AuthsignalFlowOptions = {
  tenantId: string;
  apiUrl: string;
  clientId?: string;
};

export class AuthsignalFlow {
  tenantId: string;
  apiUrl: string;

  email: AuthsignalFlowEmail;
  sms: AuthsignalFlowSms;
  whatsapp: AuthsignalFlowWhatsapp;
  passkey: AuthsignalFlowPasskey;
  inapp: AuthsignalFlowInApp;
  push: AuthsignalFlowPush;
  session: AuthsignalFlowSession;

  constructor({ tenantId, apiUrl, clientId }: AuthsignalFlowOptions) {
    if (Platform.OS !== 'ios' && Platform.OS !== 'android') {
      throw new Error('Authsignal Flows currently only supports iOS and Android');
    }

    this.tenantId = tenantId;
    this.apiUrl = apiUrl;

    AuthsignalFlowsModule.initialize(tenantId, apiUrl, clientId);

    this.email = new AuthsignalFlowEmail();
    this.sms = new AuthsignalFlowSms();
    this.whatsapp = new AuthsignalFlowWhatsapp();
    this.passkey = new AuthsignalFlowPasskey();
    this.inapp = new AuthsignalFlowInApp();
    this.push = new AuthsignalFlowPush();
    this.session = new AuthsignalFlowSession();
  }

  /**
   * Identifies an existing user on a sign-in step.
   */
  async signIn(identifier: FlowIdentifier): Promise<SignInResponse> {
    const { email, phoneNumber, username } = toNativeIdentifier(identifier);

    try {
      return await AuthsignalFlowsModule.signIn(email, phoneNumber, username);
    } catch (ex) {
      throw mapNativeError(ex);
    }
  }

  /**
   * Identifies a new user on a sign-in step that allows sign-up.
   */
  async signUp(identifier: FlowIdentifier): Promise<SignInResponse> {
    const { email, phoneNumber, username } = toNativeIdentifier(identifier);

    try {
      return await AuthsignalFlowsModule.signUp(email, phoneNumber, username);
    } catch (ex) {
      throw mapNativeError(ex);
    }
  }

  setChallengeToken(challengeToken: string): void {
    AuthsignalFlowsModule.setChallengeToken(challengeToken);
  }
}

function toNativeIdentifier(identifier: FlowIdentifier) {
  return {
    email: 'email' in identifier ? identifier.email : undefined,
    phoneNumber: 'phoneNumber' in identifier ? identifier.phoneNumber : undefined,
    username: 'username' in identifier ? identifier.username : undefined,
  };
}
