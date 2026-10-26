## include ./loop
## include /stack/concat
## include /stack/concat_string_quote

data modify storage hlmcl:data stack append from storage hlmcl:data stack[-2][0].text
function %/stack/concat_string_quote%

data modify storage hlmcl:data stack append from storage hlmcl:data stack[-2][0].extra[0]
function %/stack/concat%

data modify storage hlmcl:data stack append from storage hlmcl:data stack[-2][0].text
function %/stack/concat_string_quote%

data remove storage hlmcl:data stack[-2][0]
execute if data storage hlmcl:data stack[-2][0] run function %./loop%
