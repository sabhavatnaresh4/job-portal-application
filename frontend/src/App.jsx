import {useEffect,useMemo,useState} from 'react'
import axios from 'axios'
import {Search,MapPin,BriefcaseBusiness,UserRound,Building2,LogOut,Plus,Trash2,Pencil,Eye,CheckCircle,Clock3,Users,LayoutDashboard,X,Menu} from 'lucide-react'

const API='http://localhost:8080'
const empty={title:'',company:'',location:'',description:'',skills:'',salary:'',jobType:'Full Time',experience:'Fresher',category:'Software Development'}

function App(){
 const [user,setUser]=useState(()=>JSON.parse(localStorage.getItem('jobportal_user')||'null'))
 const [token,setToken]=useState(()=>localStorage.getItem('jobportal_token'))
 const [page,setPage]=useState('home')
 const [jobs,setJobs]=useState([]),[apps,setApps]=useState([]),[stats,setStats]=useState(null)
 const [query,setQuery]=useState(''),[location,setLocation]=useState('')
 const [showAuth,setShowAuth]=useState(false),[authMode,setAuthMode]=useState('login')
 const [showJob,setShowJob]=useState(false),[editId,setEditId]=useState(null),[job,setJob]=useState(empty)
 const [activeJob,setActiveJob]=useState(null),[message,setMessage]=useState(''),[mobile,setMobile]=useState(false)

 const headers=token?{'X-User-Id':user?.id||''}:{}
 const loadJobs=async()=>{try{const r=await axios.get(`${API}/jobs`);setJobs(r.data)}catch{setMessage('Backend is not running.')}} 
 useEffect(()=>{loadJobs()},[])
 useEffect(()=>{if(user&&user.role==='JOB_SEEKER')loadApps();if(user&&user.role==='ADMIN')loadStats()},[user])

 const loadApps=async()=>{try{setApps((await axios.get(`${API}/applications/my`,{headers})).data)}catch{}}
 const loadStats=async()=>{try{setStats((await axios.get(`${API}/admin/stats`,{headers})).data)}catch{}}

 const filtered=useMemo(()=>jobs.filter(j=>{
  const q=query.toLowerCase(),l=location.toLowerCase()
  return (!q||`${j.title} ${j.company} ${j.skills}`.toLowerCase().includes(q))&&(!l||(j.location||'').toLowerCase().includes(l))
 }),[jobs,query,location])

 const logout=()=>{localStorage.clear();setUser(null);setToken(null);setPage('home')}
 const auth=async(form)=>{
  try{
   const endpoint=authMode==='login'?'/auth/login':'/auth/register'
   const r=await axios.post(API+endpoint,form)
   if(authMode==='login'){setToken(r.data.token);localStorage.setItem('jobportal_token',r.data.token)}
   setUser(r.data.user);localStorage.setItem('jobportal_user',JSON.stringify(r.data.user));setShowAuth(false);setPage('dashboard');setMessage('Welcome to Job Portal Application!')
  }catch(e){setMessage(e.response?.data?.message||'Authentication failed')}
 }
 const submitJob=async(e)=>{
  e.preventDefault()
  try{if(editId)await axios.put(`${API}/jobs/${editId}`,job,{headers});else await axios.post(`${API}/jobs`,job,{headers});setShowJob(false);setEditId(null);setJob(empty);await loadJobs();setMessage(editId?'Job updated.':'Job posted.')}catch(e){setMessage(e.response?.data?.message||'Could not save job')}
 }
 const editJob=(j)=>{setJob({...j});setEditId(j.id);setShowJob(true)}
 const deleteJob=async(id)=>{if(!confirm('Delete this job?'))return;try{await axios.delete(`${API}/jobs/${id}`,{headers});await loadJobs();setMessage('Job deleted.')}catch(e){setMessage(e.response?.data?.message||'Delete failed')}}
 const apply=async(id)=>{
  if(!user){setShowAuth(true);setAuthMode('login');return}
  try{await axios.post(`${API}/applications/apply/${id}`,{resumeNote:'Application submitted through Job Portal Application'},{headers});setMessage('Application submitted successfully!');loadApps()}catch(e){setMessage(e.response?.data?.message||'Application failed')}
 }

 return <div className="app">
  <nav className="nav"><div className="nav-inner"><div className="logo" onClick={()=>setPage('home')}><span className="logo-icon"><BriefcaseBusiness/></span>Career<span>Hub</span></div>
   <div className={'links '+(mobile?'open':'')}><button onClick={()=>{setPage('home');setMobile(false)}}>Find Jobs</button>{user&&<button onClick={()=>{setPage('dashboard');setMobile(false)}}><LayoutDashboard size={16}/> Dashboard</button>}{!user?<><button onClick={()=>{setAuthMode('login');setShowAuth(true)}}>Login</button><button className="primary" onClick={()=>{setAuthMode('register');setShowAuth(true)}}>Get Started</button></>:<button onClick={logout}><LogOut size={16}/> Logout</button>}</div>
   <button className="hamb" onClick={()=>setMobile(!mobile)}><Menu/></button>
  </div></nav>

  {message&&<div className="message">{message}<button onClick={()=>setMessage('')}><X size={15}/></button></div>}

  {page==='home'&&<><section className="hero"><div className="hero-inner"><div className="pill">THE SMARTER WAY TO FIND WORK</div><h1>Build your future.<br/><span>Find your opportunity.</span></h1><p>Discover meaningful careers, connect with employers and take your next professional step.</p><div className="search"><div><Search/><input value={query} onChange={e=>setQuery(e.target.value)} placeholder="Job title, skills or company"/></div><div><MapPin/><input value={location} onChange={e=>setLocation(e.target.value)} placeholder="Location"/></div><button onClick={()=>document.getElementById('jobs').scrollIntoView({behavior:'smooth'})}>Search Jobs</button></div></div></section>
   <section className="stats"><div><strong>{jobs.length}+</strong><small>Active Jobs</small></div><div><strong>50+</strong><small>Hiring Companies</small></div><div><strong>10+</strong><small>Job Categories</small></div><div><strong>24/7</strong><small>Career Access</small></div></section>
   <main id="jobs" className="main"><div className="heading"><div><small>EXPLORE OPPORTUNITIES</small><h2>Latest job openings</h2><p>Find your next role from curated opportunities.</p></div></div>
    <div className="job-grid">{filtered.map(j=><article className="job-card" key={j.id}><div className="top"><div className="company-logo">{(j.company||'C')[0]}</div>{user?.role==='EMPLOYER'&&j.employerId===user.id&&<div><button className="icon" onClick={()=>editJob(j)}><Pencil size={15}/></button><button className="icon" onClick={()=>deleteJob(j.id)}><Trash2 size={15}/></button></div>}</div><span className="tag">{j.category}</span><h3>{j.title}</h3><p className="company"><Building2 size={15}/>{j.company}</p><div className="meta"><span><MapPin size={14}/>{j.location}</span><span><Clock3 size={14}/>{j.jobType}</span></div><p className="desc">{j.description}</p><div className="skills">{(j.skills||'').split(',').slice(0,3).map((s,i)=><span key={i}>{s.trim()}</span>)}</div><div className="bottom"><div><small>Salary</small><b>{j.salary}</b></div><button className="details" onClick={()=>setActiveJob(j)}>View Details <Eye size={15}/></button></div></article>)}</div>
    {!filtered.length&&<div className="empty"><Search size={42}/><h3>No jobs found</h3><p>Try another keyword or location.</p></div>}
   </main></>}

  {page==='dashboard'&&user&&<Dashboard user={user} jobs={jobs} apps={apps} stats={stats} setPage={setPage} setShowJob={setShowJob} setJob={setJob} setEditId={setEditId} deleteJob={deleteJob} apply={apply} loadApps={loadApps} headers={headers} setMessage={setMessage} />}

  {showAuth&&<Auth mode={authMode} setMode={setAuthMode} onClose={()=>setShowAuth(false)} onSubmit={auth}/>}
  {showJob&&<JobForm job={job} setJob={setJob} editId={editId} onClose={()=>{setShowJob(false);setEditId(null)}} onSubmit={submitJob}/>}
  {activeJob&&<div className="overlay"><div className="modal"><button className="close" onClick={()=>setActiveJob(null)}><X/></button><div className="big-logo">{(activeJob.company||'C')[0]}</div><span className="tag">{activeJob.category}</span><h2>{activeJob.title}</h2><p className="company"><Building2 size={16}/>{activeJob.company}</p><div className="detail-meta"><span><MapPin/> {activeJob.location}</span><span><Clock3/> {activeJob.jobType}</span><span><BriefcaseBusiness/> {activeJob.experience}</span></div><h3>About the role</h3><p>{activeJob.description}</p><h3>Skills</h3><div className="skills">{(activeJob.skills||'').split(',').map((s,i)=><span key={i}>{s.trim()}</span>)}</div><div className="apply"><div><small>Salary</small><b>{activeJob.salary}</b></div><button className="primary" onClick={()=>apply(activeJob.id)}>Apply Now</button></div></div></div>}
 </div>
}

function Auth({mode,setMode,onClose,onSubmit}){
 const [f,setF]=useState({name:'',email:'',password:'',role:'JOB_SEEKER'})
 return <div className="overlay"><div className="modal auth"><button className="close" onClick={onClose}><X/></button><div className="big-logo"><BriefcaseBusiness/></div><h2>{mode==='login'?'Welcome back':'Create your account'}</h2><p>{mode==='login'?'Sign in to continue your career journey.':'Join Job Portal Application and unlock better opportunities.'}</p><form onSubmit={e=>{e.preventDefault();onSubmit(f)}}>{mode==='register'&&<label>Full name<input required value={f.name} onChange={e=>setF({...f,name:e.target.value})}/></label>}<label>Email<input type="email" required value={f.email} onChange={e=>setF({...f,email:e.target.value})}/></label><label>Password<input type="password" required minLength="6" value={f.password} onChange={e=>setF({...f,password:e.target.value})}/></label>{mode==='register'&&<label>Account type<select value={f.role} onChange={e=>setF({...f,role:e.target.value})}><option value="JOB_SEEKER">Job Seeker</option><option value="EMPLOYER">Employer</option><option value="ADMIN">Admin (demo)</option></select></label>}<button className="primary full">{mode==='login'?'Login':'Create Account'}</button></form><p className="switch">{mode==='login'?"Don't have an account?":"Already registered?"} <button onClick={()=>setMode(mode==='login'?'register':'login')}>{mode==='login'?'Register':'Login'}</button></p></div></div>
}

function JobForm({job,setJob,editId,onClose,onSubmit}){
 const fields=['title','company','location','salary','skills']
 return <div className="overlay"><div className="modal wide"><button className="close" onClick={onClose}><X/></button><h2>{editId?'Edit job':'Post a new job'}</h2><form className="form-grid" onSubmit={onSubmit}>{fields.map(k=><label key={k}>{k}<input required value={job[k]||''} onChange={e=>setJob({...job,[k]:e.target.value})}/></label>)}<label>Job type<select value={job.jobType} onChange={e=>setJob({...job,jobType:e.target.value})}><option>Full Time</option><option>Part Time</option><option>Internship</option><option>Contract</option></select></label><label>Experience<select value={job.experience} onChange={e=>setJob({...job,experience:e.target.value})}><option>Fresher</option><option>0 - 2 Years</option><option>1 - 3 Years</option><option>3 - 5 Years</option></select></label><label>Category<select value={job.category} onChange={e=>setJob({...job,category:e.target.value})}><option>Software Development</option><option>Frontend</option><option>Backend</option><option>Data Science</option><option>Cloud</option></select></label><label className="full">Description<textarea required value={job.description} onChange={e=>setJob({...job,description:e.target.value})}/></label><button className="primary full">{editId?'Update Job':'Publish Job'}</button></form></div></div>
}

function Dashboard({user,jobs,apps,stats,setPage,setShowJob,setJob,setEditId,deleteJob,apply,setMessage}){
 if(user.role==='JOB_SEEKER')return <main className="dash"><div className="dash-head"><div><small>JOB SEEKER</small><h1>Welcome, {user.name} 👋</h1><p>Track your applications and discover your next opportunity.</p></div><button className="primary" onClick={()=>setPage('home')}>Find Jobs</button></div><div className="cards"><div><BriefcaseBusiness/><b>{jobs.length}</b><span>Available Jobs</span></div><div><CheckCircle/><b>{apps.length}</b><span>Applications</span></div><div><Clock3/><b>{apps.filter(a=>a.status==='APPLIED').length}</b><span>In Progress</span></div></div><section className="panel"><h2>My Applications</h2>{apps.length?<div className="app-list">{apps.map(a=><div className="app-row" key={a.id}><div className="company-logo">{(a.company||'C')[0]}</div><div><b>{a.jobTitle}</b><p>{a.company} · {new Date(a.appliedAt).toLocaleDateString()}</p></div><span className={'status '+a.status.toLowerCase()}>{a.status}</span></div>)}</div>:<div className="empty small"><p>You haven't applied to any jobs yet.</p><button className="primary" onClick={()=>setPage('home')}>Browse Jobs</button></div>}</section></main>
 if(user.role==='EMPLOYER')return <main className="dash"><div className="dash-head"><div><small>EMPLOYER DASHBOARD</small><h1>Welcome, {user.name}</h1><p>Manage your hiring pipeline and job listings.</p></div><button className="primary" onClick={()=>{setJob(empty);setEditId(null);setShowJob(true)}}><Plus size={17}/> Post Job</button></div><div className="cards"><div><BriefcaseBusiness/><b>{jobs.filter(j=>j.employerId===user.id).length}</b><span>My Jobs</span></div><div><Users/><b>0</b><span>Applicants</span></div><div><Eye/><b>—</b><span>Views</span></div></div><section className="panel"><h2>Your Job Listings</h2>{jobs.filter(j=>j.employerId===user.id).map(j=><div className="app-row" key={j.id}><div className="company-logo">{j.title[0]}</div><div><b>{j.title}</b><p>{j.location} · {j.jobType}</p></div><button className="icon" onClick={()=>{setJob(j);setEditId(j.id);setShowJob(true)}}><Pencil/></button><button className="icon danger" onClick={()=>deleteJob(j.id)}><Trash2/></button></div>)}</section></main>
 return <main className="dash"><div className="dash-head"><div><small>ADMIN CONSOLE</small><h1>Platform overview</h1><p>Monitor Job Portal Application activity and manage the platform.</p></div></div><div className="cards"><div><Users/><b>{stats?.users??'—'}</b><span>Users</span></div><div><BriefcaseBusiness/><b>{stats?.jobs??'—'}</b><span>Jobs</span></div><div><CheckCircle/><b>{stats?.applications??'—'}</b><span>Applications</span></div></div><section className="panel"><h2>Admin tools</h2><p>Use the navigation and job management controls to monitor the platform.</p><div className="admin-grid"><div><Building2/><b>User Management</b><span>Manage registered users from MongoDB.</span></div><div><BriefcaseBusiness/><b>Job Management</b><span>Review and remove job listings.</span></div><div><CheckCircle/><b>Applications</b><span>Monitor submitted applications.</span></div></div></section></main>
}

export default App
