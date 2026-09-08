## inline false
## include is_different_quotes
## include concat_escaped
## include get_single_quoted
## include concat_single_quote
## include set_single_quoted

# Escape, where the outputs may be wrapped in single quotes

data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"stack[-2]",plain:true}
data modify storage hlmcl:data temp.2 set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[0]
data modify storage hlmcl:data temp.0 set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[1]

data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"stack[-1]",plain:true}
data modify storage hlmcl:data temp.1 set from entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text.extra[1]

data remove storage hlmcl:data stack[-1]

execute unless function %is_different_quotes% run return run function %concat_escaped% with storage hlmcl:data temp

# Prepend a single quote to the single quoted output and re-escape to force double quotes

execute store result storage hlmcl:data temp.3 int 1 run data modify storage hlmcl:data temp.2 set value '"'
function %get_single_quoted% with storage hlmcl:data temp
function %concat_single_quote% with storage hlmcl:data temp
data modify entity @e[type=minecraft:text_display,nbt={Tags:["hlmcl:temp"]},sort=nearest,limit=1] text set value {storage:"hlmcl:data",nbt:"temp.4",plain:true}
function %set_single_quoted% with storage hlmcl:data temp

function %concat_escaped% with storage hlmcl:data temp
