// public/js/lichhen.js
// ========== CONSTANTS & HELPERS ==========
const SLOT_MINUTES = 15;
const DAY_START_MIN = 8 * 60;   // 08:00
const DAY_END_MIN   = 22 * 60;  // 22:00
const SLOT_HEIGHT   = 28;

function pad2(n){ return n.toString().padStart(2,'0'); }
function fmtTimeFromMinutes(m){
    const h = Math.floor(m/60), mm = m%60;
    return pad2(h)+':'+pad2(mm);
}
function fmtTimeFromDate(d){
    return pad2(d.getHours())+':'+pad2(d.getMinutes());
}
function fmtDateVN(d){
    return d.toLocaleDateString('vi-VN',{day:'2-digit',month:'2-digit',year:'numeric'});
}
function diffMinutes(from, to){
    if(!from || !to) return 0;
    return Math.max(0, Math.round((to.getTime() - from.getTime()) / 60000));
}

function buildTimeColumn(colEl){
    if(!colEl) return 0;
    colEl.innerHTML='';
    let slots=0;
    for(let m=DAY_START_MIN;m<=DAY_END_MIN;m+=SLOT_MINUTES){
        const div=document.createElement('div');
        div.className='cal-time-slot';
        div.textContent=fmtTimeFromMinutes(m);
        div.style.height=SLOT_HEIGHT+'px';
        colEl.appendChild(div);
        slots++;
    }
    return slots;
}

function getStatusClass(status){
    switch(status){
        case 'Hoàn thành': return 'cal-event--done';
        case 'Đã hủy':
        case 'Vắng mặt': return 'cal-event--cancel';
        case 'Đang khám': return 'cal-event--inprogress';
        case 'Chờ xác nhận':
        case 'Chưa đến': return 'cal-event--pending';
        case 'Hẹn lại': return 'cal-event--reschedule';
        case 'Đã đến': return 'cal-event--info';
        default: return '';
    }
}

// ========== GLOBALS ==========
let lhSelectedDateStr=null;
let lhCalendarMode=null;
const lhEventMap={};
let lhCurrentEvent=null;

// ========== TOOLTIP ==========
const lhTooltip=document.createElement('div');
lhTooltip.className='cal-tooltip';
document.body.appendChild(lhTooltip);

function showTooltip(targetEl,ev){
    if(!targetEl || !ev) return;
    const timeStr=`${fmtTimeFromDate(ev.start)} - ${fmtTimeFromDate(ev.end)} • ${fmtDateVN(ev.start)}`;
    const mainStr=`${ev.ten||'Khách lẻ'}${ev.phone?' - '+ev.phone:''}`;
    const dv=ev.dichVu||'';
    const bs=ev.bacSi||'Chưa chỉ định';

    lhTooltip.innerHTML=`
        <div class="cal-tooltip-time">${timeStr}</div>
        <div class="cal-tooltip-main">${mainStr}</div>
        <div class="cal-tooltip-line">${dv}</div>
        <div class="cal-tooltip-line">Bác sĩ: ${bs}</div>
    `;
    lhTooltip.style.display='block';

    const rect=targetEl.getBoundingClientRect();
    const ttRect=lhTooltip.getBoundingClientRect();
    let top=rect.top-ttRect.height-8;
    let left=rect.left+(rect.width/2)-(ttRect.width/2);
    if(top<8) top=rect.bottom+8;
    if(left<8) left=8;
    if(left+ttRect.width>window.innerWidth-8) left=window.innerWidth-ttRect.width-8;

    lhTooltip.style.top=(top+window.scrollY)+'px';
    lhTooltip.style.left=(left+window.scrollX)+'px';
}
function hideTooltip(){ lhTooltip.style.display='none'; }

// ========== MENU 3 CHẤM ==========
const apmBackdrop=document.getElementById('apm-backdrop');
const apmMenu=document.getElementById('apm-menu');
const apmSubtitle=document.getElementById('apm-subtitle');
const apmEditBtn=document.getElementById('apm-edit-btn');
const apmDeleteBtn=document.getElementById('apm-delete-btn');
const apmItems=apmMenu?apmMenu.querySelectorAll('.apm-item'):[];
window.apmCurrentEvent=null;

// map status -> extra dòng thời gian trong menu
const apmExtra = {};
apmItems.forEach(btn => {
    const sub = document.createElement('div');
    sub.className = 'apm-item-extra';
    btn.appendChild(sub);
    apmExtra[btn.dataset.status] = sub;
});

function clearApmExtra(){
    Object.values(apmExtra).forEach(el => {
        if(el) el.textContent = '';
    });
}

function closeActionMenu(){
    if(!apmMenu) return;
    apmMenu.classList.remove('is-open');
    apmBackdrop.classList.remove('is-open');
    window.apmCurrentEvent=null;
}

function openActionMenu(ev,anchorEl){
    if(!apmMenu || !apmBackdrop) return;

    lhCurrentEvent = ev;
    window.apmCurrentEvent = ev;

    const timeStr = `${fmtTimeFromDate(ev.start)} - ${fmtTimeFromDate(ev.end)} · ${fmtDateVN(ev.start)}`;
    apmSubtitle.textContent = `${ev.ten || 'Khách lẻ'} – ${timeStr}`;

    clearApmExtra();

    // ---- Logic disable nút ----
    // Sau khi khách đã đến / đang khám / hoàn thành
    const afterArriveStatuses = ['Đã đến', 'Đang khám', 'Hoàn thành'];
    const isAfterArrive = afterArriveStatuses.includes(ev.status);

    // Khi lịch đã HỦY hoặc HẸN LẠI
    const cancelStatuses = ['Đã hủy', 'Hẹn lại'];
    const isCancelled = cancelStatuses.includes(ev.status);

    apmItems.forEach(btn => {
        btn.classList.remove('is-active', 'is-disabled');
        const st = btn.dataset.status;

        // trạng thái hiện tại -> in đậm
        if (st === ev.status) {
            btn.classList.add('is-active');
        }

        // Nếu đã đến / đang khám / hoàn thành -> KHÔNG cho "Hủy lịch hẹn" & "Hẹn lại sau"
        if (isAfterArrive && (st === 'Đã hủy' || st === 'Hẹn lại')) {
            btn.classList.add('is-disabled');
        }

        // Nếu lịch đã "Đã hủy" hoặc "Hẹn lại" -> chỉ cho phép quay về "Chưa đến"
        if (isCancelled && st !== 'Chưa đến') {
            btn.classList.add('is-disabled');
        }
    });

    // ====== Extra dòng thời gian ======
    const now = new Date();

    // Đã đến: giờ + thời gian chờ
    if (ev.arrivedAt instanceof Date) {
        const el = apmExtra['Đã đến'];
        if (el) {
            const waitTo  = ev.examAt instanceof Date ? ev.examAt : now;
            const waitMin = diffMinutes(ev.arrivedAt, waitTo);
            el.textContent = `${fmtTimeFromDate(ev.arrivedAt)} – Đang chờ: ${waitMin} phút`;
        }
    }

    // Đang khám: giờ + thời gian điều trị
    if (ev.examAt instanceof Date) {
        const el = apmExtra['Đang khám'];
        if (el) {
            const treatTo  = ev.doneAt instanceof Date ? ev.doneAt : now;
            const treatMin = diffMinutes(ev.examAt, treatTo);
            el.textContent = `${fmtTimeFromDate(ev.examAt)} – Đã điều trị: ${treatMin} phút`;
        }
    }

    // Hoàn thành: giờ hoàn thành
    if (ev.doneAt instanceof Date) {
        const el = apmExtra['Hoàn thành'];
        if (el) {
            el.textContent = fmtTimeFromDate(ev.doneAt);
        }
    }

    // ====== Hiển thị menu tại vị trí 3 chấm ======
    apmBackdrop.classList.add('is-open');
    apmMenu.classList.add('is-open');

    const rect     = anchorEl.getBoundingClientRect();
    const menuRect = apmMenu.getBoundingClientRect();
    let top        = rect.bottom + 8;
    let left       = rect.right - menuRect.width;

    if (left < 8) left = 8;
    if (top + menuRect.height > window.innerHeight - 8) {
        top = rect.top - menuRect.height - 8;
        if (top < 8) top = 8;
    }

    apmMenu.style.top  = (top + window.scrollY) + 'px';
    apmMenu.style.left = (left + window.scrollX) + 'px';
}


if(apmBackdrop){
    apmBackdrop.addEventListener('click',closeActionMenu);
}

// ========== CLICK ITEM TRẠNG THÁI ==========
apmItems.forEach(btn=>{
    btn.addEventListener('click',()=>{
        if(!window.apmCurrentEvent) return;
        if(btn.classList.contains('is-disabled')) return;

        const ev=window.apmCurrentEvent;
        const st=btn.dataset.status;

        if(st==='Đã hủy'){
            closeActionMenu();
            if(window.lhOpenCancelModal) window.lhOpenCancelModal(ev);
            return;
        }
        if(st==='Hẹn lại'){
            closeActionMenu();
            if(window.lhOpenRescheduleModal) window.lhOpenRescheduleModal(ev);
            return;
        }

        updateStatusInline(ev.id,st,()=>{ window.location.reload(); });
    });
});

// Bấm bút chì: mở trang chi tiết lịch hẹn
if (apmEditBtn) {
    apmEditBtn.addEventListener('click', () => {
        if (!window.apmCurrentEvent) return;       // chưa chọn event
        const id = window.apmCurrentEvent.id;
        closeActionMenu();
        // trang detail của bạn đang là /lich-hen/{id}
        window.location.href = `/lich-hen/${id}`;
    });
}

// Bấm thùng rác: xóa lịch hẹn
if (apmDeleteBtn) {
    apmDeleteBtn.addEventListener('click', () => {
        if (!window.apmCurrentEvent) return;
        const id = window.apmCurrentEvent.id;
        if (!confirm('Bạn chắc chắn muốn xóa lịch hẹn này?')) return;
        closeActionMenu();
        // route delete hiện bạn đang dùng: /lich-hen/{id}/delete
        window.location.href = `/lich-hen/${id}/delete`;
    });
}


// ========== AJAX STATUS ==========
function updateStatusInline(id,status,onDone){
    if(status==='Đã hủy' && !window.apmCurrentEvent){
        if(!confirm('Bạn chắc chắn muốn hủy lịch hẹn này?')) return;
    }
    fetch(`/lich-hen/${id}/status-ajax`,{
        method:'POST',
        headers:{'Content-Type':'application/x-www-form-urlencoded;charset=UTF-8'},
        body:new URLSearchParams({status})
    })
    .then(r=>r.json())
    .then(res=>{
        if(!res || !res.success){
            alert(res && res.message ? res.message : 'Không thể cập nhật trạng thái');
            return;
        }
        if(typeof onDone==='function') onDone();
    })
    .catch(()=>alert('Lỗi mạng, không thể cập nhật trạng thái.'));
}
window.updateStatusInline=updateStatusInline;

// ========== RENDER EVENT (day/week) ==========
function createEventBlock(parentCol,ev){
    const start=ev.start, end=ev.end;
    const startMin=start.getHours()*60+start.getMinutes();
    const endMin=end.getHours()*60+end.getMinutes();

    const from=Math.max(startMin,DAY_START_MIN);
    const to=Math.min(endMin,DAY_END_MIN);
    if(to<=DAY_START_MIN || from>=DAY_END_MIN) return;

    const offsetMin=from-DAY_START_MIN;
    const durMin=Math.max(to-from,SLOT_MINUTES);

    const block=document.createElement('div');
    block.className='cal-event '+getStatusClass(ev.status);
    block.style.position='absolute';
    block.style.left='4px';
    block.style.right='4px';
    block.style.top=((offsetMin/SLOT_MINUTES)*SLOT_HEIGHT)+'px';
    block.style.height=((durMin/SLOT_MINUTES)*SLOT_HEIGHT)+'px';

    const titleRow=document.createElement('div');
    titleRow.className='cal-event-title-row';

    const title=document.createElement('div');
    title.className='cal-event-title';
    title.textContent=ev.ten||'Khách lẻ';
    titleRow.appendChild(title);

    const dotBtn=document.createElement('button');
    dotBtn.type='button';
    dotBtn.className='apm-dot-btn apm-dot-btn--mini';
    dotBtn.textContent='⋮';
    dotBtn.onclick=(e)=>{ e.stopPropagation(); openActionMenu(ev,dotBtn); };
    titleRow.appendChild(dotBtn);

    const meta1=document.createElement('div');
    meta1.className='cal-event-meta';
    meta1.textContent=`${fmtTimeFromDate(start)} - ${fmtTimeFromDate(end)} • ${ev.dichVu||''}`;

    const meta2=document.createElement('div');
    meta2.className='cal-event-meta';
    meta2.textContent=ev.bacSi||'Chưa chỉ định';

    block.appendChild(titleRow);
    block.appendChild(meta1);
    block.appendChild(meta2);

    block.onmouseenter=()=>showTooltip(block,ev);
    block.onmouseleave=hideTooltip;

    parentCol.appendChild(block);
}

// ========== DAY VIEW ==========
function renderDayCalendar(events){
    const timeCol=document.getElementById('cal-time-col-day');
    const main=document.getElementById('cal-main-day');
    if(!timeCol||!main) return;

    const slots=buildTimeColumn(timeCol);
    const totalHeight=slots*SLOT_HEIGHT;

    const doctors=[];
    const seen=new Set();
    events.forEach(ev=>{
        let name=(ev.bacSi||'').trim();
        if(!name) name='Chưa chỉ định';
        if(!seen.has(name)){
            seen.add(name);
            doctors.push(name);
        }
    });

    const ci=doctors.indexOf('Chưa chỉ định');
    if(ci>0){
        doctors.splice(ci,1);
        doctors.unshift('Chưa chỉ định');
    }

    main.innerHTML='';

    const header=document.createElement('div');
    header.className='cal-day-header';
    header.style.display='grid';
    header.style.gridTemplateColumns=`repeat(${doctors.length},1fr)`;
    header.style.position='sticky';
    header.style.top='0';
    header.style.zIndex='3';
    header.style.background='#f9fafb';
    header.style.borderBottom='1px solid #e5e7eb';

    doctors.forEach(name=>{
        const cell=document.createElement('div');
        cell.className='cal-day-header-cell';
        cell.textContent=name;
        header.appendChild(cell);
    });
    main.appendChild(header);

    const body=document.createElement('div');
    body.className='cal-day-body';
    body.style.height=totalHeight+'px';
    body.style.display='grid';
    body.style.gridTemplateColumns=`repeat(${doctors.length},1fr)`;
    main.appendChild(body);

    const colEls=[];
    doctors.forEach(()=>{
        const col=document.createElement('div');
        col.style.position='relative';
        col.style.borderRight='1px solid #e5e7eb';
        col.style.height=totalHeight+'px';
        colEls.push(col);
        body.appendChild(col);
    });

    events.forEach(ev=>{
        let name=(ev.bacSi||'').trim();
        if(!name) name='Chưa chỉ định';
        let idx=doctors.indexOf(name);
        if(idx<0) idx=0;
        createEventBlock(colEls[idx],ev);
    });
}

// ========== WEEK VIEW ==========
function renderWeekCalendar(events){
    const timeCol=document.getElementById('cal-time-col-week');
    const main=document.getElementById('cal-main-week');
    if(!timeCol||!main) return;

    const slots=buildTimeColumn(timeCol);
    const totalHeight=slots*SLOT_HEIGHT;

    main.innerHTML='';
    main.style.display='grid';
    main.style.gridTemplateColumns='repeat(7,1fr)';

    const base=new Date(lhSelectedDateStr);
    const dow=base.getDay()===0?7:base.getDay();
    const monday=new Date(base);
    monday.setDate(base.getDate()-(dow-1));

    const cols=[];
    for(let i=0;i<7;i++){
        const colDate=new Date(monday);
        colDate.setDate(monday.getDate()+i);
        const key=colDate.toISOString().slice(0,10);

        const wrap=document.createElement('div');
        wrap.className='cal-week-col';
        wrap.dataset.date=key;

        const head=document.createElement('div');
        head.className='cal-week-col-head';
        head.textContent=colDate.toLocaleDateString('vi-VN',{weekday:'short',day:'2-digit',month:'2-digit'});
        wrap.appendChild(head);

        const body=document.createElement('div');
        body.className='cal-week-col-body';
        body.style.height=totalHeight+'px';
        body.style.position='relative';
        wrap.appendChild(body);

        main.appendChild(wrap);
        cols.push(wrap);
    }

    events.forEach(ev=>{
        const key=ev.start.toISOString().slice(0,10);
        const col=cols.find(c=>c.dataset.date===key);
        if(!col) return;
        createEventBlock(col.querySelector('.cal-week-col-body'),ev);
    });
}

// ========== MONTH VIEW ==========
function renderMonthCalendar(events){
    const grid=document.getElementById('cal-month-grid');
    if(!grid) return;

    grid.innerHTML='';

    const base=new Date(lhSelectedDateStr);
    const first=new Date(base.getFullYear(),base.getMonth(),1);
    const dow=first.getDay()===0?7:first.getDay();
    const gridStart=new Date(first);
    gridStart.setDate(first.getDate()-(dow-1));

    const map={};
    events.forEach(ev=>{
        const key=ev.start.toISOString().slice(0,10);
        if(!map[key]) map[key]=[];
        map[key].push(ev);
    });

    for(let i=0;i<42;i++){
        const d=new Date(gridStart);
        d.setDate(gridStart.getDate()+i);
        const key=d.toISOString().slice(0,10);

        const cell=document.createElement('div');
        cell.className='cal-month-cell';

        const dateEl=document.createElement('div');
        dateEl.className='cal-month-date';
        dateEl.textContent=d.getDate();
        cell.appendChild(dateEl);

        const body=document.createElement('div');
        body.className='cal-month-body';
        cell.appendChild(body);

        (map[key]||[]).forEach(ev=>{
            const item=document.createElement('div');
            item.className='cal-event-mini '+getStatusClass(ev.status);
            item.textContent=`${fmtTimeFromDate(ev.start)} ${ev.ten||''}`;

            item.onmouseenter=()=>showTooltip(item,ev);
            item.onmouseleave=hideTooltip;
            item.onclick=(e)=>{ e.stopPropagation(); openActionMenu(ev,item); };

            body.appendChild(item);
        });

        grid.appendChild(cell);
    }
}

// ========== NAV ==========
function shiftCalendar(offset){
    const d=new Date(lhSelectedDateStr);
    if(lhCalendarMode==='week') d.setDate(d.getDate()+offset*7);
    else if(lhCalendarMode==='month') d.setMonth(d.getMonth()+offset);
    else d.setDate(d.getDate()+offset);

    const newDate=d.toISOString().slice(0,10);
    window.location.href=`/lich-hen?mode=calendar&calendarMode=${lhCalendarMode}&date=${newDate}`;
}
function onChangeCalendarDate(v){
    if(!v) return;
    window.location.href=`/lich-hen?mode=calendar&calendarMode=${lhCalendarMode}&date=${v}`;
}
window.shiftCalendar=shiftCalendar;
window.onChangeCalendarDate=onChangeCalendarDate;

// ========== INIT ==========
document.addEventListener('DOMContentLoaded',()=>{
    const holder=document.getElementById('cal-data');
    if(!holder) return;

    lhCalendarMode=holder.dataset.mode;
    lhSelectedDateStr=holder.dataset.date;

    const items=Array.from(holder.querySelectorAll('.cal-data-item'));
    const events=items.map(el=>{
        const arrivedRaw   = el.dataset.arrivedAt;
        const examRaw      = el.dataset.examAt;
        const doneRaw      = el.dataset.doneAt;

        const ev={
            id:el.dataset.id,
            start:new Date(el.dataset.start),
            end:new Date(el.dataset.end),
            status:el.dataset.status,
            ten:el.dataset.ten,
            phone:el.dataset.phone,
            bacSi:el.dataset.bacsiTen||'',
            dichVu:el.dataset.dichvu||'',
            arrivedAt: arrivedRaw ? new Date(arrivedRaw) : null,
            examAt:    examRaw ? new Date(examRaw) : null,
            doneAt:    doneRaw ? new Date(doneRaw) : null
        };
        lhEventMap[ev.id]=ev;
        return ev;
    });

    if(lhCalendarMode==='day') renderDayCalendar(events);
    else if(lhCalendarMode==='week') renderWeekCalendar(events);
    else renderMonthCalendar(events);
});
