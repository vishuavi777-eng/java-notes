// Pure-JS regression checks for question data, progress keys, filtering and backup.
// No browser or DOM rendering is claimed; MkDocs/browser checks remain separate.
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");
const root = path.resolve(__dirname, "..");
const assets = path.join(root,"docs/assets/javascripts");
const store = new Map();
const localStorage = {
  get length(){return store.size;},
  key(i){return [...store.keys()][i] ?? null;},
  getItem(k){return store.get(k) ?? null;},
  setItem(k,v){store.set(k,String(v));}
};
const window = {localStorage, location: new URL("https://example.test/java-notes/study-tracker/")};
const document = {readyState:"loading",addEventListener(){}};
const context = vm.createContext({window,document,URL,Map,Set,console});
function run(name, exports = "") {
  let code=fs.readFileSync(path.join(assets,name),"utf8");
  if(exports) code=code.replace(/\}\)\(\);\s*$/, "window.audit = {"+exports+"};\n})();");
  vm.runInContext(code,context,{filename:name});
  return window.audit;
}
let checks=0;
function check(label, fn){ fn(); checks++; console.log("PASS",label); }

run("interview-question-bank.js");
const questions=window.INTERVIEW_PRACTICE_QUESTIONS;
check("question IDs unique and required fields",()=>{
  assert.equal(new Set(questions.map(q=>q.id)).size,questions.length);
  assert(questions.every(q=>q.id&&q.skill&&q.topic&&q.level&&q.question&&q.answer.length&&q.keyPoints.length&&q.followUps.length));
});
check("all question sources exist",()=>{
  for(const q of questions) {
    const clean=q.source.replace(/\/$/,"");
    assert(fs.existsSync(path.join(root,"docs",clean+".md"))||fs.existsSync(path.join(root,"docs",clean,"index.md")),q.source);
  }
});
check("new milestones represented",()=>{
  for(const skill of ["Microservices and Resilience4j","Redis and Caching","RabbitMQ and Kafka","Design Patterns and SOLID","GenAI, LLM, RAG and Agentic AI","Docker, Jenkins and CI/CD"])
    assert(questions.some(q=>q.skill===skill));
});
const tracker=run("study-progress.js","TRACKER_PAGES, pathFromUrl, pagePathAliases, setPageCompleteForPath, isPageCompleteForPath, summarizeUnique, collectProgressBackup, restoreProgressBackup, validBackupItems");
check("existing hosted URL aliases and completion persistence",()=>{
  const full="/java-notes/java/oop/";
  tracker.setPageCompleteForPath(full,true);
  assert.equal(localStorage.getItem("study-page-complete:"+full),"true");
  assert.equal(tracker.isPageCompleteForPath("/java/oop/"),true);
  assert.equal(tracker.isPageCompleteForPath(full+"index.html"),true);
  tracker.setPageCompleteForPath(full,false);
  assert.equal(tracker.isPageCompleteForPath("/java/oop/"),false);
});
check("unique topic counts",()=>{
  const v=tracker.summarizeUnique([{key:"a",done:true},{key:"a",done:true},{key:"b",done:false}]);
  assert.equal(v.total,2); assert.equal(v.done,1); assert.equal(v.percent,50);
  assert.equal(tracker.summarizeUnique([]).percent,0);
});
check("all grouped tracker pages exist",()=>{
  assert.equal(tracker.TRACKER_PAGES.length,14);
  assert.equal(new Set(tracker.TRACKER_PAGES.map(q=>q.group)).size,6);
  for(const q of tracker.TRACKER_PAGES) assert(fs.existsSync(path.join(root,"docs/study-tracker",q.href.slice(0,-1)+".md")));
});
check("backup retains progress and confidence, excludes unrelated data",()=>{
  localStorage.setItem("study-page-complete:/genai/foundations/","true");
  localStorage.setItem("interview-practice-confidence:legacy-id","green");
  localStorage.setItem("other","secret");
  const backup=tracker.collectProgressBackup();
  assert.equal(backup.items["interview-practice-confidence:legacy-id"],"green");
  assert(!Object.hasOwn(backup.items,"other"));
  store.clear();
  tracker.restoreProgressBackup(backup);
  assert.equal(localStorage.getItem("study-page-complete:/genai/foundations/"),"true");
  assert.equal(localStorage.getItem("interview-practice-confidence:legacy-id"),"green");
  assert.equal(localStorage.getItem("other"),null);
});
const practice=run("interview-practice.js","getConfidence, setConfidence, filteredQuestions, statsFor, pickRandom");
const q=questions.find(q=>q.skill==="GenAI, LLM, RAG and Agentic AI");
const state={skill:q.skill,topic:"all",level:"all",confidence:"weak"};
check("practice skill and weak filter",()=>{
  assert(practice.filteredQuestions(state).some(x=>x.id===q.id));
  practice.setConfidence(q.id,"green");
  assert(!practice.filteredQuestions(state).some(x=>x.id===q.id));
  assert(practice.filteredQuestions({...state,confidence:"green"}).some(x=>x.id===q.id));
});
check("invalid imported confidence cannot crash stats",()=>{
  localStorage.setItem("interview-practice-confidence:"+q.id,"invalid");
  assert.equal(practice.getConfidence(q.id),"unanswered");
  const stats=practice.statsFor(questions);
  assert.equal(stats.green+stats.red+stats.yellow+stats.unanswered,questions.length);
});
check("random empty and single match",()=>{
  assert.equal(practice.pickRandom([],null),null);
  assert.equal(practice.pickRandom([q],q.id).id,q.id);
});
console.log(checks+" UI logic checks passed");
