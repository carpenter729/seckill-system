local stockKey = KEYS[1]
local usersKey = KEYS[2]
local userId = ARGV[1]

if (redis.call('sismember', usersKey, userId) == 1) then
    return -1
end

local stock = tonumber(redis.call('get', stockKey))
if (stock == nil or stock <= 0) then
    return 0
end

redis.call('decr', stockKey)
redis.call('sadd', usersKey, userId)
return 1