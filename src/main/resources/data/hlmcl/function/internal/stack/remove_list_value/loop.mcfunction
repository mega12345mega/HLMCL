## inline false
## include ./loop

data modify storage hlmcl:data temp.1 append from storage hlmcl:data stack[-1]
execute store success storage hlmcl:data temp.2 int 1 run data modify storage hlmcl:data temp.1[-1] set from storage hlmcl:data stack[-2][0]
data remove storage hlmcl:data stack[-2][0]
execute if predicate {type:int_value_check,value:{type:storage,storage:"hlmcl:data",path:"temp.2"},test:1} run return run execute if data storage hlmcl:data stack[-2][0] run function %./loop%

data remove storage hlmcl:data temp.1[-1]
data modify storage hlmcl:data temp.1 append from storage hlmcl:data stack[-2][]
