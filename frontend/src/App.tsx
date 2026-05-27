import { BrowserRouter, Routes, Route } from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import PrivateRoute from "./components/PrivateRoute";
import ResetPasswordPage from "./pages/ResetPasswordPage";
import Dashboard from "./pages/Dashboard";
import InvestorsPage from "./pages/InvestorsPage";
import AddNewInvestorPage from "./pages/AddNewInvestorPage";
import InvestorMaintenancePage from "./pages/InvestorMaintenancePage";
import InvestorAccountMaintenancePage from "./pages/InvestorAccountMaintenancePage";
 
function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />
        <Route path="/dashboard" element={<PrivateRoute><Dashboard></Dashboard></PrivateRoute>} />
        <Route path="/investors" element={<PrivateRoute><InvestorsPage></InvestorsPage></PrivateRoute>} />
        <Route path="/investors/add" element={<PrivateRoute><AddNewInvestorPage></AddNewInvestorPage></PrivateRoute>} />
        <Route path="/investors/:id" element={<PrivateRoute><InvestorMaintenancePage /></PrivateRoute>} />
        <Route path="/investor-accounts/:id" element={<InvestorAccountMaintenancePage />} />
      </Routes>
    </BrowserRouter>
  );
}
 
export default App;