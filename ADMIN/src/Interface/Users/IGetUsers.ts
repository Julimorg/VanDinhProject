export type IUsersResponse = {
    id: string,
    userName: string,
    firstName: string,
    lastName: string,
    phone: string,
    userAddress: string;
    userDob: string;
    email: string,
    userImg: string,
    status: string,
    roles: UserRoles[],

    // Tong so don hang (moi trang thai) cua user nay.
    orderCount: number,

    // Tong tien cac don da duoc duyet (Approved).
    totalSpent: number,

    // So san pham trong wishlist.
    wishlistCount: number,

    createAt: string,
    updateAt: string,
}

export type UserRoles = {
    name: string,
    description: string,
}