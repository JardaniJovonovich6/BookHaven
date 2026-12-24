import API_CONFIG from '@/config/api.config';
import { PATHS } from '@/config/path.config';
import { getEncodedRedirectUrl } from '@/lib/utils';
import React from 'react';
import { Navigate, Outlet, useLocation } from 'react-router';
import axiosInstance from '../axios-instance';
import { AUTH_TOKEN_KEY, removeStorageItem, setStorageItem } from '../storage-manager';
import { AppLoader } from '@/components/ui/loader';

const AuthContext = React.createContext({
  isAuthenticated: false,
  setIsAuthenticated: () => {},
});

const WithAuthProvider = () => {
  const location = useLocation();
  const { authenticatedUser, authChecked } = useAuthContext();

  if (!authChecked) {
    return <AppLoader />;
  }

  if (!authenticatedUser.isAuthenticated) {
    const redirectUrl = `${location.pathname}${location.search}`;
    return (
      <Navigate
        to={`${PATHS.SIGN_IN}?${getEncodedRedirectUrl(redirectUrl)}`}
        replace
      />
    );
  }

  if (!authenticatedUser.user) {
    return <AppLoader />;
  }

  return <Outlet />;
};

const AuthContextProvider = ({ children }) => {
  const [authenticatedUser, setAuthenticatedUser] = React.useState({
    isAuthenticated: false,
    user: null,
  });
  const [authChecked, setAuthChecked] = React.useState(false);

  const initialCheck = React.useRef(null);

  React.useEffect(() => {
    const controller = new AbortController();
    initialCheck.current = controller;
    axiosInstance.get(API_CONFIG.USER.PROFILE, { signal: controller.signal })
      .then(({ data }) => {
        if (!controller.signal.aborted && data) {
          setAuthenticatedUser({ isAuthenticated: true, user: data });
        }
      })
      .catch(() => {})
      .finally(() => {
        if (!controller.signal.aborted) setAuthChecked(true);
      });
    return () => controller.abort();
  }, []);

  async function signIn(credentials) {
    initialCheck.current?.abort();
    let token;
    try {
      const { data } = await axiosInstance.post(API_CONFIG.AUTH.SIGN_IN, credentials);
      token = data?.accessToken;
      if (!token) throw new Error('The server did not return a sign-in token.');
      setStorageItem(AUTH_TOKEN_KEY, token);
      const { data: user } = await axiosInstance.get(API_CONFIG.USER.PROFILE, { skipTokenRefresh: true });
      if (!user) throw new Error('Could not load your profile after sign-in.');
      setAuthenticatedUser({ isAuthenticated: true, user });
    } catch (error) {
      if (token) removeStorageItem(AUTH_TOKEN_KEY);
      throw error;
    } finally {
      setAuthChecked(true);
    }
  }

  const contextValue = {
    authenticatedUser,
    setAuthenticatedUser,
    signIn,
    authChecked,
  };

  return (
    <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>
  );
};

function useAuthContext() {
  const context = React.useContext(AuthContext);
  if (!context) {
    throw new Error(
      'useAuthContext must be used within an AuthContextProvider'
    );
  }
  return context;
}

export { useAuthContext, WithAuthProvider };
export default AuthContextProvider;
