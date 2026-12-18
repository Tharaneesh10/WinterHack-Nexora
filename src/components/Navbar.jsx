
import { Link, NavLink } from "react-router-dom";
import { BookOpen, Mic } from "lucide-react";


export default function Navbar() {
return (
<nav className="navbar">
<Link to="/" className="logo">
<BookOpen size={25} />
<span>Andaaz Se</span>
</Link>

<div className="nav-links">
<NavLink to="/">Home</NavLink>
<NavLink to="/record">Record Recipe</NavLink>
<NavLink to="/my-recipes">My Recipes</NavLink>
</div>

<Link to="/record" className="nav-button">
<Mic size={17} />
Start Recording
</Link>
</nav>
);
}