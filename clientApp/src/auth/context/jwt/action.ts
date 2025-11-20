import axios, { endpoints } from 'src/lib/axios';

// ----------------------------------------------------------------------

export type SignInParams = {
  email: string;
  password: string;
};

export type SignUpParams = {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
};

/** **************************************
 * Sign in
 *************************************** */
export const signInWithPassword = async ({ email, password }: SignInParams): Promise<void> => {
  try {
    // Spring Security expects form-urlencoded with 'username' and 'password' fields
    const formData = new URLSearchParams();
    formData.append('username', email);
    formData.append('password', password);

    await axios.post(endpoints.auth.signIn, formData, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
    });

    // Session cookie is set automatically by Spring Boot
    // No need to handle tokens - browser handles cookies
  } catch (error) {
    console.error('Error during sign in:', error);
    throw error;
  }
};

/** **************************************
 * Sign out
 *************************************** */
export const signOut = async (): Promise<void> => {
  try {
    await axios.post(endpoints.auth.signOut);
    // Session is invalidated on server, cookie becomes stale
  } catch (error) {
    console.error('Error during sign out:', error);
    throw error;
  }
};

/** **************************************
 * Sign up (Not implemented - stub to prevent import errors)
 *************************************** */
export const signUp = async (params: SignUpParams): Promise<void> => {
  console.log('Sign up not implemented:', params);
  throw new Error('Sign up is not implemented');
};
