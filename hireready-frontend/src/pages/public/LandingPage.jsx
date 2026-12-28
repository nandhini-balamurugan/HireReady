import React from 'react';
import { Link } from 'react-router-dom';
import {
  Sparkles,
  FileSearch,
  Target,
  BrainCircuit,
  Building2,
  ShieldCheck,
  ArrowRight,
  CheckCircle2,
} from 'lucide-react';

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-white text-slate-900">
      {/* Top Navbar */}
      <header className="border-b border-slate-100 sticky top-0 bg-white/90 backdrop-blur z-30">
        <div className="max-w-7xl mx-auto px-4 sm:px-8 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-indigo-600 flex items-center justify-center shadow-sm">
              <Sparkles className="w-5 h-5 text-white" />
            </div>
            <span className="text-lg font-extrabold tracking-tight text-slate-900">HireReady</span>
          </Link>
          <div className="flex items-center gap-3">
            <Link
              to="/login"
              className="px-4 py-2 text-sm font-semibold text-slate-700 hover:text-indigo-600 transition"
            >
              Sign In
            </Link>
            <Link
              to="/register"
              className="px-4 py-2 rounded-xl bg-indigo-600 text-white text-sm font-semibold hover:bg-indigo-700 transition shadow-sm"
            >
              Get Started
            </Link>
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-to-b from-indigo-50/70 via-white to-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-8 py-20 sm:py-28 text-center">
          <span className="inline-flex items-center gap-1.5 px-3.5 py-1 rounded-full text-xs font-semibold bg-indigo-100 text-indigo-700 mb-6">
            <Sparkles className="w-3.5 h-3.5" />
            AI-Powered Placement Intelligence System
          </span>
          <h1 className="text-4xl sm:text-6xl font-extrabold tracking-tight text-slate-900 max-w-4xl mx-auto leading-tight">
            Turn Campus Preparation into{' '}
            <span className="text-indigo-600">Offer Letters</span>
          </h1>
          <p className="mt-6 text-lg text-slate-600 max-w-2xl mx-auto">
            Analyze PDF resumes automatically, uncover skill gaps against real job requirements,
            rank opportunities with transparent matching percentages, and master interviews with AI.
          </p>
          <div className="mt-9 flex flex-col sm:flex-row gap-3 justify-center">
            <Link
              to="/register"
              className="inline-flex items-center justify-center gap-2 px-6 py-3.5 rounded-xl bg-indigo-600 text-white font-semibold hover:bg-indigo-700 transition shadow-lg shadow-indigo-500/20"
            >
              Launch Your Portal
              <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/login"
              className="inline-flex items-center justify-center px-6 py-3.5 rounded-xl bg-white border border-slate-200 text-slate-700 font-semibold hover:bg-slate-50 transition"
            >
              Sign In to Dashboard
            </Link>
          </div>
        </div>
      </section>

      {/* Feature Grid */}
      <section className="max-w-7xl mx-auto px-4 sm:px-8 py-16">
        <div className="text-center mb-12">
          <h2 className="text-2xl sm:text-3xl font-bold text-slate-900">Built for Every Placement Stakeholder</h2>
          <p className="mt-2 text-slate-600">One unified platform connecting Students, Recruiters, and Placement Cells.</p>
        </div>
        <div className="grid md:grid-cols-3 gap-6">
          {[
            {
              icon: FileSearch,
              title: 'AI Resume Analysis',
              desc: 'Upload PDF resumes for instant skill extraction, section segmentation, quality score (0–100), and improvement suggestions.',
            },
            {
              icon: Target,
              title: 'Explainable Job Matching',
              desc: 'Compare skills with weighted semantic scoring (exact=1.0, related family=0.6) so students see exactly what to learn next.',
            },
            {
              icon: BrainCircuit,
              title: 'AI Interview & Aptitude Prep',
              desc: 'Generate Java, Python, SQL, React, Spring Boot, DBMS, OOP, DSA, resume-based, and MCQ aptitude questions on demand.',
            },
            {
              icon: Building2,
              title: 'Recruiter Screening Suite',
              desc: 'Post roles, filter applicants by skill or compatibility score, inspect student profiles, download PDFs, and shortlist talent.',
            },
            {
              icon: ShieldCheck,
              title: 'Admin Governance & Reports',
              desc: 'Approve recruiter accounts, moderate jobs, monitor applications, and export placement readiness summaries.',
            },
            {
              icon: CheckCircle2,
              title: 'Enterprise JWT Security',
              desc: 'BCrypt hashing, stateless JWT tokens, role-based access control, magic-byte PDF checks, and MySQL 8.0 normalization.',
            },
          ].map((f) => {
            const Icon = f.icon;
            return (
              <div key={f.title} className="rounded-2xl border border-slate-200 p-6 bg-white hover:shadow-md transition">
                <div className="w-11 h-11 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center mb-4">
                  <Icon className="w-5 h-5" />
                </div>
                <h3 className="text-lg font-bold text-slate-900">{f.title}</h3>
                <p className="mt-2 text-sm text-slate-600 leading-relaxed">{f.desc}</p>
              </div>
            );
          })}
        </div>
      </section>

      {/* Matching Formula Spotlight */}
      <section className="max-w-7xl mx-auto px-4 sm:px-8 pb-20">
        <div className="rounded-3xl bg-slate-900 text-white p-8 sm:p-12 grid lg:grid-cols-2 gap-8 items-center">
          <div>
            <p className="text-xs font-bold uppercase tracking-wider text-indigo-300 mb-2">
              Transparent Matching Engine
            </p>
            <h2 className="text-2xl sm:text-3xl font-bold">No Black-Box Scores</h2>
            <p className="mt-3 text-slate-300 text-sm leading-relaxed">
              Every compatibility card breaks down exact skill matches, transferable skill-family matches
              (like <code className="text-indigo-200">SQL</code> → <code className="text-indigo-200">MySQL</code>),
              missing skills, and CGPA/branch eligibility gates.
            </p>
          </div>
          <div className="bg-slate-800/80 border border-slate-700 rounded-2xl p-6 text-sm space-y-3">
            <div className="flex justify-between">
              <span className="text-slate-400">Student Skills</span>
              <span className="font-medium text-white text-right">Java, HTML, CSS, JS, React.js, SQL</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">Job Requirements</span>
              <span className="font-medium text-white text-right">Java, Spring Boot, MySQL, React.js, Microservices</span>
            </div>
            <div className="border-t border-slate-700 pt-3 flex justify-between">
              <span className="text-slate-400">Exact Match</span>
              <span className="font-bold text-amber-300">2 / 5 = 40%</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">Weighted Semantic Match</span>
              <span className="font-bold text-emerald-400">(1 + 1 + 0.6 + 0 + 0) / 5 = 52%</span>
            </div>
          </div>
        </div>
      </section>

      <footer className="border-t border-slate-200 py-8 text-center text-xs text-slate-500">
        HireReady – AI-Powered Placement Intelligence System • Spring Boot 3 • React • MySQL 8.0
      </footer>
    </div>
  );
}
