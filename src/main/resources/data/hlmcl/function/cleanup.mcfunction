data modify storage hlmcl:data exit_value set value 0
data remove storage hlmcl:data return_type
data remove storage hlmcl:data return_value
data modify storage hlmcl:data globals.runtime set value {}
data modify storage hlmcl:data localvars set value {}
data modify storage hlmcl:data stack set value []
data remove storage hlmcl:data temp
data remove storage hlmcl:data long_array
kill @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]}]
