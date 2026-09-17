data modify storage hlmcl:data stack set value []
data modify storage hlmcl:data localvars set value {}
data remove storage hlmcl:data temp
data remove storage hlmcl:data long_array
kill @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]}]
