## include set

# Escape key
$data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"stack[$(0)]",plain:true}
data modify storage hlmcl:data temp.2 set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[0]
data modify storage hlmcl:data temp.3 set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[1]

# Set
function %set% with storage hlmcl:data temp
