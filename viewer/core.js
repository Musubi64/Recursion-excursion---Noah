'use strict';
const MapColors = {
 key(a,b){return JSON.stringify([a,b].sort());},
 parse(text){
  const nodes=[],colors=new Map();
  for(const [index,line] of text.split(/\r?\n/).entries()){
   if(!line.trim())continue;
   const match=line.trim().match(/^([A-Za-z0-9_-]+)\s*:\s*([0-4])(?:\s*->\s*(.*))?$/);
   if(!match)throw new Error(`Line ${index+1}: use name: color -> neighbor names.`);
   const name=match[1];
   if(colors.has(name))throw new Error(`Line ${index+1}: ${name} appears more than once.`);
   const neighbors=match[3]===undefined?null:match[3].trim()?match[3].trim().split(/\s+/):[];
   if(neighbors&&neighbors.some(n=>!n.match(/^[A-Za-z0-9_-]+$/)))throw new Error(`Line ${index+1}: separate neighbor names with spaces.`);
   if(neighbors&&new Set(neighbors).size!==neighbors.length)throw new Error(`Line ${index+1}: a neighbor appears more than once.`);
   colors.set(name,Number(match[2]));nodes.push({name,color:Number(match[2]),neighbors});
  }
  const hasNeighbors=nodes.length>0&&nodes.every(n=>n.neighbors!==null),edges=[],seen=new Set(),byName=new Map(nodes.map(n=>[n.name,n]));
  if(hasNeighbors)for(const node of nodes)for(const neighbor of node.neighbors){
   if(!byName.has(neighbor))throw new Error(`Include the printed line for neighbor ${neighbor}.`);
   const key=this.key(node.name,neighbor);if(!seen.has(key)){edges.push([node.name,neighbor]);seen.add(key);}
  }
  return {nodes,colors,edges,hasNeighbors};
 }
};
if(typeof module!=='undefined')module.exports=MapColors;
