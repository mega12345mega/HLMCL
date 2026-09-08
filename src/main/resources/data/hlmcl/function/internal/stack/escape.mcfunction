## inline false
## include is_single_quoted
## include concat_single_quote

# Escape, but may output a string wrapped in single quotes
data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"stack[-1]",plain:true}
data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[1]
execute unless function %is_single_quoted% run return 0

# Prepend a single quote and re-escape to force double quotes
data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]
function %concat_single_quote% with storage hlmcl:data temp
data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"temp.1",plain:true}
data modify storage hlmcl:data stack[-1] set string entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[1] 1
