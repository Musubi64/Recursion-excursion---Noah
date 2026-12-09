'use strict';
const maps=JSON.parse(document.getElementById('maps').textContent);
const palette=[{name:'Uncolored',fill:'#fff',ink:'#182936'},{name:'Red',fill:'#ed1c24',ink:'#fff'},{name:'Blue',fill:'#0057ff',ink:'#fff'},{name:'Yellow',fill:'#ffdf00',ink:'#182936'},{name:'Green',fill:'#009b3a',ink:'#fff'}];
const ns='http://www.w3.org/2000/svg',byId=id=>document.getElementById(id);
let current=maps[0],result=MapColors.parse(''),colors=result.colors;
function element(tag,attrs={},text){const el=document.createElementNS(ns,tag);for(const [key,value] of Object.entries(attrs))el.setAttribute(key,value);if(text!==undefined)el.textContent=text;return el;}
function geographic(colored){
 const geo=current.geography,svg=element('svg',{viewBox:geo.viewBox.join(' '),class:current.id==='practice'?'practice-map':'',role:'img','aria-label':colored?'Colors from printed output':'Original map'});
 for(const shape of geo.shapes){const color=palette[colored?(colors.get(shape.id)||0):0];const path=element('path',{d:shape.d,class:'canton','data-name':shape.id,'fill-rule':'evenodd',fill:color.fill});svg.append(path);}
 for(const region of geo.regions){const value=colored?(colors.get(region.id)||0):0,color=palette[value],isSwiss=current.id==='switzerland';
 const point=isSwiss&&region.id==='12'?{x:195,y:82}:isSwiss&&region.id==='16'?{x:355,y:120}:region;
 if(point!==region)svg.append(element('line',{x1:region.x,y1:region.y,x2:point.x,y2:point.y,stroke:'#52687a','stroke-width':'.5'}));
 const label=element('text',{x:point.x,y:point.y,'text-anchor':'middle','dominant-baseline':'middle',class:isSwiss?'map-number':'small-map-number',fill:color.ink},region.id);
 label.style.fill=color.ink;label.style.stroke=color.fill;svg.append(label);
 }
 return svg;
}
function graph(){
 const geo=current.geography,svg=element('svg',{viewBox:'0 0 1000 650',role:'img','aria-label':'Graph from student printed output'}),[left,top,width,height]=geo.viewBox;
 if(!result.hasNeighbors){svg.append(element('text',{x:500,y:325,'text-anchor':'middle',class:'empty'},'Paste color and neighbor output to show your graph.'));return svg;}
 const anchors=new Map(geo.regions.map(r=>[r.id,r]));
 const positions=new Map(result.nodes.map((node,i)=>{const r=anchors.get(node.name);return [node.name,r?{x:80+(r.x-left)/width*840,y:65+(r.y-top)/height*520}:{x:500+360*Math.cos(i*2*Math.PI/result.nodes.length),y:325+240*Math.sin(i*2*Math.PI/result.nodes.length)}];}));
 const points=[...positions.values()];
 for(let step=0;step<180;step++)for(let i=0;i<points.length;i++)for(let j=i+1;j<points.length;j++){
  let dx=points[j].x-points[i].x,dy=points[j].y-points[i].y,d=Math.hypot(dx,dy);
  if(d<83){if(d<.001){dx=1;dy=1;d=Math.SQRT2;}const shift=(83-d)*.32;points[i].x-=dx/d*shift;points[i].y-=dy/d*shift;points[j].x+=dx/d*shift;points[j].y+=dy/d*shift;}
 }
 for(const p of points){p.x=Math.min(950,Math.max(50,p.x));p.y=Math.min(600,Math.max(50,p.y));}
 for(const [a,b]of result.edges){const p=positions.get(a),q=positions.get(b);svg.append(element('line',{x1:p.x,y1:p.y,x2:q.x,y2:q.y,class:'edge','data-a':a,'data-b':b}));}
 for(const node of result.nodes){const p=positions.get(node.name),g=element('g',{class:'node','data-name':node.name,transform:`translate(${p.x},${p.y})`});g.append(element('circle',{r:30,fill:'#fff'}));g.append(element('text',{y:1,'text-anchor':'middle','dominant-baseline':'middle'},node.name));svg.append(g);}
 return svg;
}
function status(text){byId('status').textContent=text;byId('status').hidden=!text;}
function render(){
 byId('reference').replaceChildren(geographic(false));byId('coloring').replaceChildren(geographic(true));byId('constructed').replaceChildren(graph());
 byId('credit').hidden=current.id!=='switzerland';
 const source=byId('source');source.replaceChildren();current.source.trimEnd().split('\n').forEach((line,i)=>{const row=document.createElement('span');row.className='source-line';row.dataset.line=i+1;row.textContent=line;source.append(row);});
}
for(const item of maps)byId('test-case').add(new Option(item.label,item.id));
byId('test-case').addEventListener('change',()=>{current=maps.find(map=>map.id===byId('test-case').value);result=MapColors.parse('');colors=result.colors;byId('colors').value='';status('');render();});
byId('colors-form').addEventListener('submit',event=>{
 event.preventDefault();
 try{const next=MapColors.parse(byId('colors').value);result=next;colors=result.colors;render();
 status('');
 }catch(error){status(error.message);}
});
byId('clear').addEventListener('click',()=>{result=MapColors.parse('');colors=result.colors;byId('colors').value='';status('');render();});
for(const [i,color]of palette.entries()){const item=document.createElement('span'),swatch=document.createElement('span');item.className='color-key';swatch.className='swatch';swatch.style.background=color.fill;item.append(swatch,`${i} · ${color.name}`);byId('legend').append(item);}
render();
