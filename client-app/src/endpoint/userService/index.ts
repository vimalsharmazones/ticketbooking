export const apiPrefix = "/api/v1";

const users = apiPrefix + "/user";
const roles = apiPrefix + "/role";

export const userApi = {
  base: users,
  byId: (id: string) => `${users}/${id}`,
  page: (page: number, size: number) =>
    `${users}/page?page=${page}&size=${size}`,
  test: users + "/test",
};

export const roleApi = {
  base: roles,
  byId: (id: string) => `${roles}/${id}`,
  page: (page: number, size: number) =>
    `${roles}/page?page=${page}&size=${size}`,
};
