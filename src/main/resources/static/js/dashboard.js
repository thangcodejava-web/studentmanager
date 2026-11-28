'use strict';
const $ = id => document.getElementById(id);
const API = '/api/students';
const fields = ['studentCode','fullName','email','phone','className'];
const state = {students: [], classes: [], editClassId: null, deleteClassId: null, classBusy: false, view: 'students', page: 1, keyword: '', className: '', loaded: false, editId: null, deleteId: null, saving: false, deleting: false};
const text = value => String(value ?? '').trim();
const normalize = value => text(value).toLocaleLowerCase('vi');
const classKey = student => normalize(student.className);
const icons = name => `<svg aria-hidden="true"><use href="#i-${name}"/></svg>`;
async function request(path = '', options = {}, base = API) {
  const response = await fetch(base + path, {...options, headers: {'Accept': 'application/json', ...(options.body ? {'Content-Type': 'application/json'} : {})}});
  if (!response.ok) {
    const message = {400:'Thông tin không hợp lệ.',404:'Không tìm thấy dữ liệu.',409:'Dữ liệu bị trùng hoặc xung đột.',500:'Máy chủ không xử lý được yêu cầu.'}[response.status] || 'Yêu cầu thất bại.';
    throw new Error(`${message} (HTTP ${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}
function notice(message, error = false) {
  $('notice').textContent = message; $('notice').classList.toggle('error',error); $('notice').hidden = !message;
}
function classGroups() {
  const groups = new Map(state.classes.map(c => [normalize(c.className), {id:c.id,key:normalize(c.className),name:text(c.className),count:0}]));
  state.students.forEach(s => { const key = classKey(s); if (!key) return; if (!groups.has(key)) groups.set(key,{key,name:text(s.className),count:0}); groups.get(key).count++; });
  return [...groups.values()].sort((a,b) => a.name.localeCompare(b.name,'vi',{numeric:true}));
}
function renderStats() {
  const groups = classGroups();
  $('totalCount').textContent = state.students.length;
  $('classCount').textContent = groups.length;
  $('emailCount').textContent = state.students.filter(s => text(s.email)).length;
  $('classFilter').replaceChildren(new Option('Tất cả lớp',''));
  $('classOptions').replaceChildren(new Option('Chưa xếp lớp',''));
  for (const group of groups) {
    $('classFilter').add(new Option(group.name,group.key));
    $('classOptions').add(new Option(group.name,group.name));
  }
  if (!groups.some(g => g.key === state.className)) state.className = '';
  $('classFilter').value = state.className;
  $('classGrid').replaceChildren();
  for (const group of groups) {
    const button = document.createElement('button'); button.type = 'button'; button.className = 'class-card';
    const label = document.createElement('strong'); label.textContent = group.name;
    const count = document.createElement('small'); count.textContent = `${group.count} sinh viên · Xem danh sách`;
    button.append(label,count); button.addEventListener('click', () => { state.className = group.key; $('classFilter').value = group.key; state.keyword = ''; $('keyword').value = ''; state.page = 1; navigate('students'); }); $('classGrid').append(button);
  }
  if (!groups.length) { const p = document.createElement('p'); p.className = 'empty'; p.textContent = 'Chưa có lớp nào. Mở Danh sách lớp để thêm lớp mới.'; $('classGrid').append(p); }
  renderClassTable(groups);
}
function cell(row,value,cls='') {const td = row.insertCell(); td.textContent = text(value) || '—'; if(cls) td.className=cls; return td;}
function emptyRow(message) {const row = $('rows').insertRow(); const td = row.insertCell(); td.colSpan=7; td.className='empty'; td.textContent=message;}
function renderTable() {
  $('rows').replaceChildren();
  if (!state.loaded) {emptyRow('Chưa tải được dữ liệu. Nhấn Làm mới để thử lại.'); $('resultCount').textContent='Chưa có dữ liệu'; $('prevPage').disabled=true; $('nextPage').disabled=true; return;}
  const keyword=normalize(state.keyword);
  const filtered=state.students.filter(s => (!state.className || classKey(s)===state.className) && (!keyword || fields.some(f => normalize(s[f]).includes(keyword))));
  const size=Number($('pageSize').value); const pages=Math.max(1,Math.ceil(filtered.length/size)); state.page=Math.max(1,Math.min(state.page,pages));
  const start=(state.page-1)*size;
  filtered.slice(start,start+size).forEach((s,i) => {
    const row=$('rows').insertRow(); cell(row,start+i+1); cell(row,s.studentCode,'student-code');
    const name=row.insertCell(); const person=document.createElement('div'); person.className='person'; const avatar=document.createElement('span'); avatar.className='person-icon'; avatar.textContent=text(s.fullName).split(/\s+/).filter(Boolean).slice(-2).map(v=>v[0].toUpperCase()).join('') || 'SV'; const label=document.createElement('span'); label.textContent=text(s.fullName)||'—'; person.append(avatar,label); name.append(person);
    cell(row,s.email); cell(row,s.phone); const classCell=row.insertCell(); const tag=document.createElement('span'); tag.className='class-tag'; tag.textContent=text(s.className)||'Chưa xếp lớp'; classCell.append(tag);
    const actions=row.insertCell(); const wrap=document.createElement('div'); wrap.className='actions';
    for (const [kind,label,icon,fn] of [['edit','Sửa','edit',()=>openEdit(s.id)],['delete','Xóa','trash',()=>openDelete(s)]]) { const b=document.createElement('button'); b.type='button'; b.className=`action ${kind}`; b.innerHTML=icons(icon)+label; b.setAttribute('aria-label',`${label} ${text(s.studentCode)}`); b.addEventListener('click',fn); wrap.append(b); }
    actions.append(wrap);
  });
  if (!filtered.length) emptyRow('Không tìm thấy sinh viên nào.');
  $('resultCount').textContent=filtered.length?`Hiển thị ${start+1}–${Math.min(start+size,filtered.length)} / ${filtered.length} sinh viên`:'0 sinh viên';
  $('pageNumber').textContent=`${state.page} / ${pages}`; $('prevPage').disabled=state.page<=1; $('nextPage').disabled=state.page>=pages;
}
async function loadStudents() {
  $('refresh').disabled=true; $('connection').textContent='Đang tải...'; $('connection').className='connection';
  try {
    const [data, classes]=await Promise.all([request(), request('', {}, '/api/classes')]); if(!Array.isArray(data)||!Array.isArray(classes)) throw new Error('Phản hồi API không hợp lệ.');
    state.classes=classes; state.students=data.sort((a,b)=>text(a.studentCode).localeCompare(text(b.studentCode),'vi',{numeric:true})); state.loaded=true;
    $('connection').textContent='API đã kết nối'; $('connection').className='connection online'; renderStats(); renderTable(); return true;
  } catch(error) { $('connection').textContent='Lỗi kết nối'; $('connection').className='connection offline'; notice('Không tải được danh sách: '+error.message,true); if(!state.loaded)renderTable(); return false; }
  finally {$('refresh').disabled=false;}
}
function navigate(view) { if(location.hash !== '#'+view) location.hash=view; else showView(view); }
function showView(view) {
  state.view=['overview','students','classes'].includes(view)?view:'students';
  const meta={overview:['Tổng quan','Tổng quan','Thống kê hồ sơ sinh viên và phân bố theo lớp.'],students:['Sinh viên','Quản lý sinh viên','Quản lý hồ sơ, tìm kiếm và cập nhật thông tin sinh viên.'],classes:['Lớp học','Danh sách lớp','Quản lý lớp học, xem sĩ số và phân lớp sinh viên.']}[state.view];
  $('crumb').textContent=meta[0]; $('pageTitle').textContent=meta[1]; $('pageDescription').textContent=meta[2];
  document.querySelectorAll('[data-view]').forEach(a=>{const active=a.dataset.view===state.view;a.classList.toggle('active',active); if(active)a.setAttribute('aria-current','page');else a.removeAttribute('aria-current');});
  $('classPanel').hidden=state.view!=='overview'; $('classManagePanel').hidden=state.view!=='classes'; $('addClass').hidden=state.view!=='classes'; $('studentPanel').hidden=state.view==='classes'; $('addStudent').hidden=state.view==='classes';
  document.body.classList.remove('mobile-open'); $('overlay').hidden=true; syncMenu(); renderTable();
}
function syncMenu(){const mobile=matchMedia('(max-width:760px)').matches; $('menuToggle').setAttribute('aria-expanded', String(mobile?document.body.classList.contains('mobile-open'):!document.body.classList.contains('sidebar-collapsed')));}
function openForm(student=null) {
  state.editId=student?.id||null; $('studentForm').reset(); $('formError').hidden=true;
  $('dialogTitle').textContent=student?'Sửa thông tin sinh viên':'Thêm sinh viên'; $('dialogDescription').textContent=student?'Cập nhật các trường cần thay đổi.':'Điền thông tin hồ sơ sinh viên.';
  $('saveStudent').textContent=student?'Lưu thay đổi':'Lưu sinh viên';
  fields.forEach(f=>$('studentForm').elements.namedItem(f).value=f==='className'?(classGroups().find(c=>c.key===classKey(student||{}))?.name||''):(student?.[f]??''));
  $('studentDialog').showModal();
}
async function openEdit(id) {try {const s=await request('/'+encodeURIComponent(id)); if(!$('studentDialog').open&&!$('deleteDialog').open)openForm(s);}catch(error){notice(error.message,true);}}
function openDelete(s) {state.deleteId=s.id; $('deleteDescription').textContent=`Bạn có chắc chắn muốn xóa ${text(s.fullName)} (${text(s.studentCode)}) khỏi danh sách?`; $('deleteError').hidden=true; $('deleteDialog').showModal();}
function setBusy(kind,busy) {state[kind]=busy; const save=kind==='saving'; (save?[$('saveStudent'),$('closeDialog'),$('cancelDialog')]:[$('confirmDelete'),$('cancelDelete')]).forEach(el=>el.disabled=busy);}
$('studentForm').addEventListener('submit',async e=>{
  e.preventDefault(); if(state.saving)return; const data=Object.fromEntries(fields.map(f=>[f,text($('studentForm').elements.namedItem(f).value)]));
  $('formError').hidden=true;
  if(!data.studentCode||!data.fullName||!data.email) {$('formError').textContent='Vui lòng nhập mã, họ tên và email.';$('formError').hidden=false;return;}
  if(state.students.some(s=>s.id!==state.editId && normalize(s.studentCode)===normalize(data.studentCode))) {$('formError').textContent='Mã sinh viên đã tồn tại.';$('formError').hidden=false;return;}
  const id=state.editId; setBusy('saving',true);
  try {await request(id?'/'+encodeURIComponent(id):'',{method:id?'PUT':'POST',body:JSON.stringify(data)}); $('studentDialog').close(); if(!id){state.keyword='';state.className='';state.page=1;$('keyword').value='';navigate('students');} notice(id?'Đã cập nhật thông tin sinh viên.':'Đã thêm sinh viên mới.'); await loadStudents();}
  catch(error){$('formError').textContent=error.message;$('formError').hidden=false;}finally{setBusy('saving',false);}
});
$('confirmDelete').addEventListener('click',async()=>{if(state.deleting||!state.deleteId)return;setBusy('deleting',true);$('deleteError').hidden=true;try{await request('/'+encodeURIComponent(state.deleteId),{method:'DELETE'});$('deleteDialog').close();notice('Đã xóa sinh viên.');await loadStudents();}catch(error){$('deleteError').textContent=error.message;$('deleteError').hidden=false;}finally{setBusy('deleting',false);}});
$('addStudent').addEventListener('click',()=>openForm());
for(const id of ['closeDialog','cancelDialog'])$(id).addEventListener('click',()=>$('studentDialog').close());
$('cancelDelete').addEventListener('click',()=>$('deleteDialog').close());
$('studentDialog').addEventListener('cancel',e=>{if(state.saving)e.preventDefault();});$('deleteDialog').addEventListener('cancel',e=>{if(state.deleting)e.preventDefault();});
$('filterForm').addEventListener('submit',e=>{e.preventDefault();state.keyword=$('keyword').value;state.className=$('classFilter').value;state.page=1;renderTable();});
$('keyword').addEventListener('input',()=>{state.keyword=$('keyword').value;state.page=1;renderTable();});
$('classFilter').addEventListener('change',()=>{state.className=$('classFilter').value;state.page=1;renderTable();});
$('resetFilter').addEventListener('click',()=>{state.keyword='';state.className='';state.page=1;$('keyword').value='';$('classFilter').value='';renderTable();});
$('pageSize').addEventListener('change',()=>{state.page=1;renderTable();});$('prevPage').addEventListener('click',()=>{state.page--;renderTable();});$('nextPage').addEventListener('click',()=>{state.page++;renderTable();});
$('refresh').addEventListener('click',()=>{notice('');loadStudents();});$('allStudents').addEventListener('click',()=>{$('resetFilter').click();navigate('students');});
$('menuToggle').addEventListener('click',()=>{if(matchMedia('(max-width:760px)').matches){document.body.classList.toggle('mobile-open');$('overlay').hidden=!document.body.classList.contains('mobile-open');}else document.body.classList.toggle('sidebar-collapsed');syncMenu();});
$('overlay').addEventListener('click',()=>{document.body.classList.remove('mobile-open');$('overlay').hidden=true;syncMenu();});
window.addEventListener('hashchange',()=>showView(location.hash.slice(1)));window.addEventListener('resize',syncMenu);
function renderClassTable(groups) {
  $('classRows').replaceChildren();
  for (const [i,c] of groups.entries()) {
    const row=$('classRows').insertRow(); cell(row,i+1); cell(row,c.name,'student-code'); cell(row,c.count);
    const td=row.insertCell(), wrap=document.createElement('div'); wrap.className='actions';
    const view=()=>{state.className=c.key; state.keyword=''; $('keyword').value=''; $('classFilter').value=c.key; state.page=1; navigate('students');};
    for (const [label,icon,kind,fn,disabled] of [['Xem SV','users','edit',view,false],['Sửa','edit','edit',()=>openClass(c),!c.id],['Xóa','trash','delete',()=>openDeleteClass(c),!c.id||c.count>0]]) {
      const b=document.createElement('button'); b.type='button'; b.className='action '+kind; b.innerHTML=icons(icon)+label; b.disabled=disabled; b.setAttribute('aria-label',label+' '+c.name);
      if(label==='Xóa'&&c.count>0)b.title='Không thể xóa lớp đang có sinh viên'; b.addEventListener('click',fn); wrap.append(b);
    } td.append(wrap);
  }
  if(!groups.length){const td=$('classRows').insertRow().insertCell();td.colSpan=4;td.className='empty';td.textContent='Chưa có lớp nào. Nhấn Thêm lớp để bắt đầu.';}
}
function openClass(c=null) {
  state.editClassId=c?.id||null; $('classForm').reset(); $('classError').hidden=true;
  $('classDialogTitle').textContent=c?'Sửa lớp':'Thêm lớp'; $('saveClass').textContent=c?'Lưu thay đổi':'Lưu lớp';
  $('classForm').elements.namedItem('className').value=c?.name||''; $('classDialog').showModal();
}
function openDeleteClass(c) {state.deleteClassId=c.id; $('deleteClassDescription').textContent='Bạn có chắc chắn muốn xóa lớp '+c.name+'?'; $('deleteClassError').hidden=true; $('deleteClassDialog').showModal();}
function classBusy(busy){state.classBusy=busy;for(const id of ['saveClass','cancelClass','closeClass','confirmDeleteClass','cancelDeleteClass'])$(id).disabled=busy;}
$('addClass').addEventListener('click',()=>openClass());
$('refreshClasses').addEventListener('click',()=>{notice('');loadStudents();});
for(const id of ['closeClass','cancelClass'])$(id).addEventListener('click',()=>$('classDialog').close());
$('cancelDeleteClass').addEventListener('click',()=>$('deleteClassDialog').close());
for(const id of ['classDialog','deleteClassDialog'])$(id).addEventListener('cancel',e=>{if(state.classBusy)e.preventDefault();});
$('classForm').addEventListener('submit',async e=>{
  e.preventDefault();if(state.classBusy)return; const className=text($('classForm').elements.namedItem('className').value), id=state.editClassId;
  $('classError').hidden=true;
  if(!className||state.classes.some(c=>c.id!==id&&normalize(c.className)===normalize(className))){$('classError').textContent=className?'Lớp đã tồn tại.':'Vui lòng nhập tên lớp.';$('classError').hidden=false;return;}
  classBusy(true);try{await request(id?'/'+encodeURIComponent(id):'',{method:id?'PUT':'POST',body:JSON.stringify({className})},'/api/classes');$('classDialog').close();notice(id?'Đã cập nhật lớp và hồ sơ sinh viên.':'Đã thêm lớp mới.');await loadStudents();}catch(error){$('classError').textContent=error.message;$('classError').hidden=false;}finally{classBusy(false);}
});
$('confirmDeleteClass').addEventListener('click',async()=>{if(state.classBusy||!state.deleteClassId)return;classBusy(true);try{await request('/'+encodeURIComponent(state.deleteClassId),{method:'DELETE'},'/api/classes');$('deleteClassDialog').close();notice('Đã xóa lớp.');await loadStudents();}catch(error){$('deleteClassError').textContent=error.message;$('deleteClassError').hidden=false;}finally{classBusy(false);}});
showView(location.hash.slice(1));loadStudents();
