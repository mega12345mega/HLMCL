data modify storage hlmcl:data stack set value []
data modify storage hlmcl:data localvars set value {}
data modify storage hlmcl:data temp set value {}

# stack/escape
summon minecraft:text_display ~ ~ ~ {Tags:["hlmcl:temp"]}
