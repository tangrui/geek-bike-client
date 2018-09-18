
class GeekBikeController

  @isCompatible: ->
    window.geekBikeDirective isnt null

  constructor: (@callback) ->
    @active = true

  updateAvailable: ->
    return false if not @active

    @acc = window.geekBikeDirective.acc
    @yaw = window.geekBikeDirective.yaw
    @callback this
    true

exports = exports ? @
exports.bkcore ||= {}
exports.bkcore.controllers ||= {}
exports.bkcore.controllers.GeekBikeController = GeekBikeController
