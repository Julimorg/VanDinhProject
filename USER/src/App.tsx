import ConfigProvider from 'antd/es/config-provider';
import 'antd/dist/reset.css';
import { BrowserRouter } from 'react-router-dom';
import 'react-toastify/dist/ReactToastify.css';
import React, { useEffect } from 'react';
import DefaultRouter from './Router/DefaultRoute/Router';
import GlobalWebSocketListener from './Provider/GlobalWebSocketListener';
import { useAuthStore } from './Middleware/useAuthStoreWithLocal';
import { auth_api_handler } from './Api/Api_Handler/auth_api';

// A10: access/refresh token khong con duoc luu localStorage (chi con trong memory, nguon that
// su la cookie httpOnly). Sau khi reload trang, memory mat accessToken du nguoi dung van con
// phien hop le trong cookie - buoc nay thu silent-refresh 1 lan luc app vua load de khoi phuc
// lai accessToken, tranh Router hieu nham la da dang xuat.
const useBootstrapAuth = () => {
  const id = useAuthStore((state) => state.id);
  const accessToken = useAuthStore((state) => state.accessToken);
  const isBootstrapped = useAuthStore((state) => state.isBootstrapped);
  const setTokens = useAuthStore((state) => state.setTokens);
  const clearTokens = useAuthStore((state) => state.clearTokens);
  const setBootstrapped = useAuthStore((state) => state.setBootstrapped);

  useEffect(() => {
    if (isBootstrapped) return;

    if (!id || accessToken) {
      setBootstrapped();
      return;
    }

    auth_api_handler.RefreshToken()
      .then((res) => {
        const { userName, email, userImg, id: currentId } = useAuthStore.getState();
        setTokens(res.data.accessToken, null, userName, email ?? null, userImg ?? null, currentId);
      })
      .catch(() => {
        clearTokens();
      })
      .finally(() => {
        setBootstrapped();
      });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isBootstrapped]);

  return isBootstrapped;
};

function App() {
  const isBootstrapped = useBootstrapAuth();

  if (!isBootstrapped) {
    return null;
  }

  return (
    <React.StrictMode>
      <ConfigProvider>
        <BrowserRouter>
          <GlobalWebSocketListener />
          <DefaultRouter />
          {/* <PrivateRoute /> */}
        </BrowserRouter>
      </ConfigProvider>
    </React.StrictMode>
  );
}

export default App;
