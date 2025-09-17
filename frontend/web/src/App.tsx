// Routes:

import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import Login from "./pages/Login";
import Upload from "./pages/Upload";
import Download from "./pages/Download";

export default function App() {
  return (
    <BrowserRouter>
      <nav>
        <Link to="/">Login</Link> | <Link to="/upload">Upload</Link> | <Link to="/download">Download</Link>
      </nav>
      <Routes>
        <Route path="/" element={<Login />} />
        <Route path="/upload" element={<Upload />} />
        <Route path="/download" element={<Download />} />
      </Routes>
    </BrowserRouter>
  );
}

// Provides simple navigation; login page sends credentials to backend /auth/login. 
// Backend (Week 3) will respond with JWT.
// Users authenticate once → sessionStorage holds JWT.
// Then all future API calls (Axios) include JWT automatically.

// Backend: verifies JWT → only allows authorized uploads/downloads.

