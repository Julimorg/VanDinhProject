export interface AuthState {
  accessToken: string | null;
  refreshToken: string | null;
  userName: string | null;
  email?: string | null;
  userImg?: string | null;
  id: string | null;
  // true sau khi da thu silent-refresh 1 lan luc app vua load - Router doi co gia tri nay
  // truoc khi quyet dinh redirect /login, tranh dang xuat nham nguoi dung con phien hop le
  // (access/refresh token that gio chi nam trong cookie httpOnly, khong con trong localStorage).
  isBootstrapped: boolean;
  setTokens: (
    accessToken: string | null,
    refreshToken: string | null,
    userName: string | null,
    email: string | null,
    userImg: string | null,
    id: string | null) => void;
  clearTokens: () => void;
  setBootstrapped: () => void;
}