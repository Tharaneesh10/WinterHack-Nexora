import { Link } from "react-router-dom";
import {
  Mic, Heart, BookOpen, ArrowRight, Sparkles
} from "lucide-react";


export default function Home() {
return (
<main>
<section className="hero">
<div className="hero-content">
<span className="eyebrow">
<Sparkles size={15} /> EVERY RECIPE HAS A STORY
</span>

<h1>
Preserve the taste<br />
<span>of traditions.</span>
</h1>

<p>
Turn your grandmother's voice, secret ingredients,
and cooking wisdom into recipes your family can cherish forever.
</p>

<Link to="/record" className="primary-button">
<Mic size={19} /> Record a Recipe
<ArrowRight size={18} />
</Link>

<div className="hero-note">
<Heart size={16} />
Every family's tradition deserves to be remembered.
</div>
</div>

<div className="hero-art">
<div className="food-circle">
<span>🥘</span>
</div>
<div className="floating-note">
<Heart size={16} /> Made with love, passed down forever
</div>
</div>
</section>

<section className="steps-section">
<div className="section-heading">
<span className="eyebrow">SIMPLE AS THAT</span>
<h2>From her voice to your table.</h2>
<p>Three little steps to preserve a lifetime of cooking wisdom.</p>
</div>

<div className="steps-grid">
<article className="step-card">
<div className="step-icon"><Mic /></div>
<span>01</span>
<h3>Record</h3>
<p>Let your loved ones explain their recipe in their own words.</p>
</article>

<article className="step-card">
<div className="step-icon"><Sparkles /></div>
<span>02</span>
<h3>Understand</h3>
<p>AI turns their stories and cooking cues into clear instructions.</p>
</article>

<article className="step-card">
<div className="step-icon"><BookOpen /></div>
<span>03</span>
<h3>Preserve</h3>
<p>Save a beautiful recipe that your family can revisit anytime.</p>
</article>
</div>
</section>
</main>
);
}