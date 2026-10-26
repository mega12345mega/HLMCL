## inline false
## include ./loop
## include ./concat_quoted_key
## include /stack/concat

execute if data storage hlmcl:data stack[-2][0].text run return run function %./concat_quoted_key%

data modify storage hlmcl:data stack append from storage hlmcl:data stack[-2][0]
function %/stack/concat%

data remove storage hlmcl:data stack[-2][0]
execute if data storage hlmcl:data stack[-2][0] run function %./loop%
