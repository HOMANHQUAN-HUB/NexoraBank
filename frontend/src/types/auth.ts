export interface LoginFormData {
  email: string;
  password: string;
}
 
export interface LoginResponse {
  id?: number;
  accessToken?: string;      
  username: string;  
  lastLogin?: string;
  resetRequired: Boolean;
}