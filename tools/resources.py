from pathlib import Path
import json
build=Path('src/main/resources')
a=build/'assets/createaddition_batteries'
d=build/'data/createaddition_batteries'
def put(p,x):
 p.parent.mkdir(exist_ok=True,parents=True)
 p.write_text(json.dumps(x,ensure_ascii=False,indent=2),encoding='utf8')
def get(p):return json.loads(p.read_text(encoding='utf8'))
for m in ('top','bottom','middle','single'):
 b=a/'models/block'
 model=get(b/(m+'.json'))
 model['textures']={k:v.replace('block/','block/flow_') for k,v in model['textures'].items()}
 put(b/('flow_'+m+'.json'),model)
for f in ('models/item','blockstates'):
 put(a/f/'flow_battery.json',json.loads((a/f/'dense_accumulator.json').read_text().replace('createaddition_batteries:block/','createaddition_batteries:block/flow_')))
for lang,title in [('en_us','Flow Battery'),('zh_cn','液流电池')]:
 p=a/'lang'/(lang+'.json')
 put(p,{**get(p),'block.createaddition_batteries.flow_battery':title})
id='createaddition_batteries:flow_battery'
put(build/'data/minecraft/tags/block/mineable/pickaxe.json',{'values':['createaddition_batteries:dense_accumulator',id]})
p=d/'loot_table/blocks'
put(p/'flow_battery.json',json.loads((p/'dense_accumulator.json').read_text().replace('dense_accumulator','flow_battery')))
keys=['createaddition:copper_wire','createaddition:zinc_sheet','create:andesite_casing','create:copper_sheet','minecraft:water_bucket']
put(d/'recipe/flow_battery.json',dict(type='createaddition_batteries:sealed_flow',category='redstone',pattern=[' W ','ZAC',' B '],key={k:{'item':v} for k,v in zip('WZACB',keys)},result={'id':id,'count':1}))
