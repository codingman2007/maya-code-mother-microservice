/**
 * 预览 iframe 可视化选点：向子文档注入桥接脚本，并通过 postMessage 与主站通信。
 * 仅当预览与主站同源时可注入；子页通过 window.parent.postMessage 回传选中元素。
 */

export const VISUAL_EDIT_MESSAGE_TYPE = 'MAYA_VISUAL_EDIT'
export const ELEMENT_SELECTED_MESSAGE_TYPE = 'MAYA_ELEMENT_SELECTED'

export interface VisualEditElementPayload {
  tagName: string
  id: string
  className: string
  textPreview: string
  selector: string
  outerHtmlPreview: string
}

export type VisualEditCommand =
  | { type: typeof VISUAL_EDIT_MESSAGE_TYPE; action: 'enable'; parentOrigin: string }
  | { type: typeof VISUAL_EDIT_MESSAGE_TYPE; action: 'disable' }
  | { type: typeof VISUAL_EDIT_MESSAGE_TYPE; action: 'clearSelection' }

/** 子窗口内执行的桥接脚本（字符串注入） */
function buildBridgeScriptSource(): string {
  return `(function(){
if(window.__MAYA_VISUAL_EDIT_INSTALLED__)return;
window.__MAYA_VISUAL_EDIT_INSTALLED__=true;
var T='${VISUAL_EDIT_MESSAGE_TYPE}';
var S='${ELEMENT_SELECTED_MESSAGE_TYPE}';
var ST={enabled:false,parentOrigin:'*',hoverEl:null,selectedEl:null,installed:false};
function clearHover(){
  if(ST.hoverEl&&ST.hoverEl!==ST.selectedEl){
    ST.hoverEl.style.outline='';
    ST.hoverEl.style.outlineOffset='';
  }
  ST.hoverEl=null;
}
function applyHover(el){
  if(ST.hoverEl===el)return;
  clearHover();
  if(!el||el===document.documentElement||el===document.body)return;
  ST.hoverEl=el;
  el.style.outline='2px solid rgba(24,144,255,0.65)';
  el.style.outlineOffset='2px';
}
function setSelected(el){
  if(ST.selectedEl){
    ST.selectedEl.style.outline='';
    ST.selectedEl.style.outlineOffset='';
  }
  ST.selectedEl=el;
  if(el){
    el.style.outline='2px solid #0050b3';
    el.style.outlineOffset='2px';
  }
}
function cssPath(el){
  if(!el||el.nodeType!==1)return'';
  if(el.id)return'#'+el.id;
  var parts=[];
  var cur=el;
  while(cur&&cur.nodeType===1&&cur!==document.body){
    var tag=cur.tagName.toLowerCase();
    var parent=cur.parentElement;
    if(!parent){parts.unshift(tag);break;}
    var children=parent.children;
    var idx=1;
    for(var i=0;i<children.length;i++){
      if(children[i]===cur)break;
      if(children[i].tagName===cur.tagName)idx++;
    }
    var same=0;
    for(var j=0;j<children.length;j++){
      if(children[j].tagName===cur.tagName)same++;
    }
    var seg=same>1?tag+':nth-of-type('+idx+')':tag;
    parts.unshift(seg);
    cur=parent;
  }
  return parts.join(' > ');
}
function elementInfo(el){
  if(!el)return null;
  var cls=el.className;
  if(typeof cls!=='string')cls='';
  var text=(el.innerText||'').replace(/\\s+/g,' ').trim().slice(0,200);
  var html=el.outerHTML||'';
  return{
    tagName:el.tagName.toLowerCase(),
    id:el.id||'',
    className:cls,
    textPreview:text,
    selector:cssPath(el),
    outerHtmlPreview:html.slice(0,500)
  };
}
function onMove(e){
  if(!ST.enabled)return;
  var el=document.elementFromPoint(e.clientX,e.clientY);
  if(!el)return;
  while(el&&el.nodeType!==1)el=el.parentElement;
  if(!el||el===document.documentElement||el===document.body){clearHover();return;}
  if(el===ST.selectedEl)return;
  applyHover(el);
}
function onClick(e){
  if(!ST.enabled)return;
  e.preventDefault();
  e.stopPropagation();
  e.stopImmediatePropagation();
  var el=document.elementFromPoint(e.clientX,e.clientY);
  if(!el)return;
  while(el&&el.nodeType!==1)el=el.parentElement;
  if(!el||el===document.documentElement||el===document.body)return;
  setSelected(el);
  var info=elementInfo(el);
  try{
    window.parent.postMessage({type:S,payload:info},ST.parentOrigin||'*');
  }catch(err){}
}
function install(){
  if(ST.installed)return;
  ST.installed=true;
  document.addEventListener('mousemove',onMove,true);
  document.addEventListener('click',onClick,true);
}
function uninstall(){
  if(!ST.installed)return;
  ST.installed=false;
  document.removeEventListener('mousemove',onMove,true);
  document.removeEventListener('click',onClick,true);
  clearHover();
  setSelected(null);
}
window.addEventListener('message',function(ev){
  var d=ev.data;
  if(!d||d.type!==T)return;
  if(d.action==='enable'){
    ST.enabled=true;
    ST.parentOrigin=d.parentOrigin||'*';
    install();
  }else if(d.action==='disable'){
    ST.enabled=false;
    uninstall();
  }else if(d.action==='clearSelection'){
    if(ST.selectedEl){
      setSelected(null);
    }
  }
});
})();`
}

export function getPreviewOrigin(previewUrl: string): string {
  return new URL(previewUrl, window.location.href).origin
}

/** 同源时向 iframe 文档注入桥接脚本 */
export function injectVisualEditBridge(iframe: HTMLIFrameElement): boolean {
  try {
    const doc = iframe.contentDocument
    const win = iframe.contentWindow
    if (!doc || !win) return false

    const existed = (win as unknown as { __MAYA_VISUAL_EDIT_INSTALLED__?: boolean })
      .__MAYA_VISUAL_EDIT_INSTALLED__
    if (existed) return true

    const script = doc.createElement('script')
    script.text = buildBridgeScriptSource()
    ;(doc.head || doc.documentElement).appendChild(script)
    return true
  } catch {
    return false
  }
}

export function postVisualEditToIframe(
  iframe: HTMLIFrameElement,
  command: VisualEditCommand,
  targetOrigin: string,
): void {
  iframe.contentWindow?.postMessage(command, targetOrigin)
}

/** 将选中元素摘要追加到用户提示词，供后端使用 */
export function appendElementContextToPrompt(
  userText: string,
  payload: VisualEditElementPayload,
): string {
  const lines = [
    userText.trim(),
    '',
    '---',
    '[上下文：用户在预览页面中选中的元素]',
    `选择器：${payload.selector}`,
    `标签：${payload.tagName}`,
  ]
  if (payload.id) lines.push(`id：${payload.id}`)
  if (payload.className) lines.push(`class：${payload.className}`)
  if (payload.textPreview) lines.push(`文本摘要：${payload.textPreview}`)
  lines.push(`HTML片段：${payload.outerHtmlPreview}`)
  return lines.join('\n')
}

/** Alert 中展示的简短说明 */
export function formatSelectedElementAlertMessage(payload: VisualEditElementPayload): string {
  const idPart = payload.id ? `#${payload.id}` : ''
  const sel = payload.selector || '(无选择器)'
  return `已选中元素：<${payload.tagName}${idPart}> — ${sel}`
}

export function createVisualEditParentMessageListener(options: {
  iframe: () => HTMLIFrameElement | null | undefined
  previewUrl: () => string
  onElementSelected: (payload: VisualEditElementPayload) => void
}): () => void {
  const handler = (ev: MessageEvent) => {
    const preview = options.previewUrl()
    if (!preview) return
    const iframe = options.iframe()
    if (!iframe?.contentWindow || ev.source !== iframe.contentWindow) return
    let origin: string
    try {
      origin = getPreviewOrigin(preview)
    } catch {
      return
    }
    if (ev.origin !== origin) return
    const data = ev.data as { type?: string; payload?: VisualEditElementPayload }
    if (data?.type === ELEMENT_SELECTED_MESSAGE_TYPE && data.payload) {
      options.onElementSelected(data.payload)
    }
  }
  window.addEventListener('message', handler)
  return () => window.removeEventListener('message', handler)
}
