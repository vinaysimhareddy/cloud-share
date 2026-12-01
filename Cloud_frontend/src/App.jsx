import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { useClerk, useUser } from "@clerk/react";
import { useEffect } from "react";
import Landing from "./pages/landing";
import Dashboard from "./pages/Dashboard";
import Upload from "./pages/Upload";
import MyFiles from "./pages/MyFiles";
import Transaction from "./pages/Transactions";
import Subcription from "./pages/Subscription";

const ProtectedRoute = ({ children }) => {
  const { isLoaded, isSignedIn } = useUser();
  const { redirectToSignIn } = useClerk();

  useEffect(() => {
    if (isLoaded && !isSignedIn) {
      redirectToSignIn({ returnUrl: window.location.pathname });
    }
  }, [isLoaded, isSignedIn, redirectToSignIn]);

  if (!isLoaded || !isSignedIn) return null;

  return children;
};

const App = () => {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Landing />} />
        <Route
          path="/dashboard"
          element={<ProtectedRoute><Dashboard /></ProtectedRoute>}
        />
        <Route
          path="/upload"
          element={<ProtectedRoute><Upload /></ProtectedRoute>}
        />
        <Route
          path="/my-files"
          element={<ProtectedRoute><MyFiles /></ProtectedRoute>}
        />
        <Route
          path="/subcriptions"
          element={<ProtectedRoute><Subcription /></ProtectedRoute>}
        />
        <Route
          path="/transactions"
          element={<ProtectedRoute><Transaction /></ProtectedRoute>}
        />
        <Route path="/*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;