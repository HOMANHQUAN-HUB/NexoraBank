export type LoginResponse = {
  id: number;
  accessToken: string;
  refreshToken: string;
  username: string;
  role: string;
  lastLogin: string;
};

export type LoginFormData = {
  username: string;
  password: string;
};

export type FieldErrors = {
  username?: string;
  password?: string;
};

export type ResetPasswordFormData = {
  newPassword: string;
  confirmPassword: string;
};

export type PasswordRules = {
  minLength: boolean;
  hasNumber: boolean;
  hasLetter: boolean;
};