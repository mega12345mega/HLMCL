## include loop

data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"stack[-1]",plain:true}
data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra
data modify storage hlmcl:data stack append from storage hlmcl:data stack[-1][0]
data remove storage hlmcl:data stack[-2][0]

execute if data storage hlmcl:data stack[-2][0] run function %loop%

data remove storage hlmcl:data stack[-2]
