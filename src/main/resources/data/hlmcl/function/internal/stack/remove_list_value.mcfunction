## include loop

$data modify storage hlmcl:data temp.1 set value $(0)

execute if data storage hlmcl:data stack[-2][0] run function %loop%

data remove storage hlmcl:data stack[-1]
data modify storage hlmcl:data stack[-1] set from storage hlmcl:data temp.1
