
import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AuthState } from '../Interface/Auth/IAuth';

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      accessToken: null,
      refreshToken: null,
      userName: null,
      email: null,
      userImg: null,
      id: null,
      isBootstrapped: false,
      setTokens: (
        accessToken: string | null,
        refreshToken: string | null,
        userName: string | null,
        email: string | null,
        userImg: string | null,
        id: string | null
      ) => {
        set({
          accessToken,
          refreshToken,
          userName,
          email,
          userImg,
          id
        });
      },
      clearTokens: () => {
        set({
          accessToken: null,
          refreshToken: null,
          userName: null,
          email: null,
          userImg: null,
          id: null
        });
      },
      setBootstrapped: () => set({ isBootstrapped: true }),
    }),
    {
      name: 'auth-storage',
      // A10: access/refresh token KHONG con duoc ghi xuong localStorage - neu trang bi XSS,
      // script doc localStorage se khong con lay duoc token (token that gio chi song trong
      // bo nho JS cua phien hien tai, va nguon that su la cookie httpOnly server set, JS
      // khong doc duoc). Chi luu cac field hien thi, khong nhay cam.
      partialize: (state) => ({
        userName: state.userName,
        email: state.email,
        userImg: state.userImg,
        id: state.id,
      }),
    }
  )
);
