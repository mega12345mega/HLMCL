data remove storage hlmcl:data temp
data remove storage hlmcl:data long_array
kill @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1]
