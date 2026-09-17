execute if predicate {type:int_value_check,value:{type:storage,storage:"hlmcl:data",path:"return_type"},test:1} run data modify storage hlmcl:data exit_value set from storage hlmcl:data return_value
data remove storage hlmcl:data return_type
data remove storage hlmcl:data return_value
data remove storage hlmcl:data temp
data remove storage hlmcl:data long_array
kill @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1]
return run data get storage hlmcl:data exit_value
