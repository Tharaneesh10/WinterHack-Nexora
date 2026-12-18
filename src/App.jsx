import { BrowserRouter, Routes, Route } from "react-router-dom";
import Navbar from "./components/Navbar";
import Record from "./pages/Record";
import Home from "./pages/Home";
import "./App.css";


function Placeholder({ title }) {
return <div className="placeholder"><h1>{title}</h1><p>Coming soon...</p></div>;
}

export default function App() {
return (
<BrowserRouter>
<Navbar />
<Routes>
<Route path="/" element={<Home />} />
<Route path="/record" element={<Record />} />
<Route path="/my-recipes" element={<Placeholder title="My Recipes" />} />
</Routes>
</BrowserRouter>
);
}