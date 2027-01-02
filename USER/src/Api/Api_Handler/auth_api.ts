import type { ILoginRequest, ILoginResponse } from "../../Interface/Auth/ILogin";
import type { ILogOutRequest } from "../../Interface/Auth/ILogOut";
import type { IRefreshTokenResponse } from "../../Interface/Auth/IRefreshToken";
import type { IRegisterRequest, IRegisterResponse } from "../../Interface/Auth/IRegister";
import type { IApiResponse } from "../../Interface/IApiResponse";
import { useAuthStore } from "../../Middleware/useAuthStoreWithLocal";
import axiosClient from "../Axios/axiosClient";

export const auth_api_handler = {
    Login: async(body: ILoginRequest): Promise<IApiResponse<ILoginResponse>> => {
        const url = `/auth/log-in`
        const res = await axiosClient.post(url, body)
        return res.data
    },

    LogOut: async (body: ILogOutRequest): Promise<IApiResponse<void>> => {
        const url = '/auth/log-out';
        const res = await axiosClient.post(url, body);
        return res.data;
    },

     RefreshToken: async (): Promise<IApiResponse<IRefreshTokenResponse>> => {
        const url = '/auth/refresh-token';
        // A10: refreshToken khong con duoc luu localStorage nen sau khi reload trang, gia tri
        // trong memory co the la null - trong truong hop do khong gui header Authorization,
        // de CookieBearerTokenFilter o BE tu doc refresh_token tu cookie httpOnly thay the.
        const refreshToken = useAuthStore.getState().refreshToken;

        const res = await axiosClient.get<IApiResponse<IRefreshTokenResponse>>(url, {
            headers: refreshToken ? { Authorization: `Bearer ${refreshToken}` } : {},
        });
        if (!res.data.data.accessToken) {
            throw new Error('Response refresh token không hợp lệ');
        }
        return res.data;
    },

    register: async (body: IRegisterRequest): Promise<IApiResponse<IRegisterResponse>> => {
        const url = `/auth/sign-up`;
        const res = await axiosClient.post(url, body, {
        headers: { 'Content-Type': 'application/json' },
        });

        return res.data;
    },

    verifyEmail: async (email: string): Promise<IApiResponse<void>> => {
        const url = `/reset-pass/verify-email/${email}`;
        const res = await axiosClient.post(url);
        return res.data;
    },

    verifyOtp: async (email: string, otp: number): Promise<IApiResponse<{ resetToken: string }>> => {
        const url = `/reset-pass/verify-otp/${email}`;
        const res = await axiosClient.post(url, { otp });
        return res.data;
    },

    changePassword: async (email: string, body: { password: string; newPassword: string; resetToken: string }): Promise<IApiResponse<void>> => {
        const url = `/reset-pass/change-password/${email}`;
        const res = await axiosClient.patch(url, body);
        return res.data;
    },
}