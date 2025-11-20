import axios, {endpoints} from 'src/lib/axios';

// ----------------------------------------------------------------------

/**
 * SESSION-BASED AUTH ACTIONS
 *
 * Uses Spring Boot form-based login with session cookies.
 * No JWT tokens - authentication is handled via HTTP-only cookies.
 */

export type SignInParams = {
  email: string;
  password: string;
};

/** **************************************
 * Sign in
 *************************************** */
export const signInWithPassword = async ({email, password}: SignInParams): Promise<void> => {
  try {
    // Spring Boot form login expects application/x-www-form-urlencoded
    // and uses 'username' field (not 'email')
    const formData = new URLSearchParams();
    formData.append('username', email);
    formData.append('password', password);

    await axios.post(endpoints.auth.signIn, formData, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
    });

    // No need to handle response - session cookie is set automatically
  } catch (error) {
    console.error('Error during sign in:', error);
    throw error;
  }
};

export const signUp = async (): Promise<void> => {
  throw new Error('Not implemented');
};

/** **************************************
 * Sign out
 *************************************** */
export const signOut = async (): Promise<void> => {
  try {
    await axios.post(endpoints.auth.signOut);
    // Session cookie is cleared automatically by the backend
  } catch (error) {
    console.error('Error during sign out:', error);
    throw error;
  }
};
